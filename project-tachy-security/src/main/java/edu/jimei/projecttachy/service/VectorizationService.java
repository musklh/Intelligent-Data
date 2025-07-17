package edu.jimei.projecttachy.service;

import edu.jimei.projecttachy.entity.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;

import java.net.MalformedURLException;
import java.util.List;

@Service
public class VectorizationService {

    private static final Logger logger = LoggerFactory.getLogger(VectorizationService.class);

    private final VectorStore vectorStore;

    public VectorizationService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void vectorizeDataSource(DataSource dataSource) {
        if (dataSource.getLocation() == null || dataSource.getLocation().isEmpty()) {
            logger.warn("DataSource '{}' has no location, skipping vectorization.", dataSource.getName());
            return;
        }

        try {
            logger.info("Starting vectorization for DataSource: {}", dataSource.getName());
            
            // 1. Create a Resource from the data source location (assuming it's a URL or file path)
            Resource resource = new UrlResource(dataSource.getLocation());

            // 2. Use TikaDocumentReader to load and parse the document
            TikaDocumentReader documentReader = new TikaDocumentReader(resource);
            List<Document> documents = documentReader.get();
            
            // 3. Add metadata to the documents
            documents.forEach(doc -> {
                doc.getMetadata().put("dataSourceId", dataSource.getId());
                doc.getMetadata().put("dataSourceName", dataSource.getName());
            });

            // 4. Add the documents to the vector store
            vectorStore.add(documents);
            
            logger.info("Successfully vectorized {} documents for DataSource: {}", documents.size(), dataSource.getName());

        } catch (MalformedURLException e) {
            logger.error("Invalid URL for DataSource location: {}", dataSource.getLocation(), e);
        } catch (Exception e) {
            logger.error("Failed to vectorize DataSource: {}", dataSource.getName(), e);
        }
    }
} 
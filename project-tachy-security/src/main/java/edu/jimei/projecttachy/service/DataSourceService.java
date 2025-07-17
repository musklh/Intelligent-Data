package edu.jimei.projecttachy.service;

import edu.jimei.projecttachy.entity.DataSource;
import edu.jimei.projecttachy.repository.DataSourceRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class DataSourceService {
    private final DataSourceRepository dataSourceRepository;
    private final VectorizationService vectorizationService;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();


    public DataSourceService(DataSourceRepository dataSourceRepository, VectorizationService vectorizationService) {
        this.dataSourceRepository = dataSourceRepository;
        this.vectorizationService = vectorizationService;
    }

    public List<DataSource> findAll() { return dataSourceRepository.findAll(); }
    
    public DataSource save(DataSource ds) {
        DataSource savedDataSource = dataSourceRepository.save(ds);
        // Asynchronously vectorize the data source
        executorService.submit(() -> vectorizationService.vectorizeDataSource(savedDataSource));
        return savedDataSource;
    }

    public void delete(Long id) { dataSourceRepository.deleteById(id); }
    public Optional<DataSource> findById(Long id) { return dataSourceRepository.findById(id); }
} 
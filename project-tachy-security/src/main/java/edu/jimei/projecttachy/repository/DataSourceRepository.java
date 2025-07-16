package edu.jimei.projecttachy.repository;

import edu.jimei.projecttachy.entity.DataSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DataSourceRepository extends JpaRepository<DataSource, Long> {
    // 可扩展自定义查询
} 
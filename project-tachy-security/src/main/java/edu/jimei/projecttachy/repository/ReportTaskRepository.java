package edu.jimei.projecttachy.repository;

import edu.jimei.projecttachy.entity.ReportTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReportTaskRepository extends JpaRepository<ReportTask, Long> {} 
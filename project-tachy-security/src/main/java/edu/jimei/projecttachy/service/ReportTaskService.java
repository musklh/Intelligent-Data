package edu.jimei.projecttachy.service;

import edu.jimei.projecttachy.entity.ReportTask;
import edu.jimei.projecttachy.repository.ReportTaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReportTaskService {
    @Autowired
    private ReportTaskRepository reportTaskRepository;

    public List<ReportTask> findAll() { return reportTaskRepository.findAll(); }
    public Optional<ReportTask> findById(Long id) { return reportTaskRepository.findById(id); }
    public ReportTask save(ReportTask task) { return reportTaskRepository.save(task); }
    // 可扩展刷新、下载等业务
} 
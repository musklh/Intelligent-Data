package edu.jimei.projecttachy.controller;

import edu.jimei.projecttachy.entity.ReportTask;
import edu.jimei.projecttachy.service.ReportTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    @Autowired
    private ReportTaskService reportTaskService;

    @GetMapping
    public List<ReportTask> getAll() {
        return reportTaskService.findAll();
    }

    @GetMapping("/{id}")
    public ReportTask getById(@PathVariable Long id) {
        return reportTaskService.findById(id).orElseThrow();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReportTask create(@RequestBody ReportTask task) {
        // The 'dataSource' field in ReportTask is just a string name for now.
        // This will be used by the refresh/generation logic to find the actual DataSource entity.
        if (task.getDataSource() == null || task.getDataSource().isEmpty()) {
            throw new IllegalArgumentException("Data source name must be provided to create a report.");
        }
        task.setStatus("Pending");
        return reportTaskService.save(task);
    }

    @PutMapping("/{id}")
    public ReportTask update(@PathVariable Long id, @RequestBody ReportTask task) {
        task.setId(id);
        return reportTaskService.save(task);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        reportTaskService.findById(id).ifPresent(task -> reportTaskService.save(task));
    }

    @PostMapping("/{id}/refresh")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void refresh(@PathVariable Long id) {
        reportTaskService.refreshReportTask(id);
    }
} 
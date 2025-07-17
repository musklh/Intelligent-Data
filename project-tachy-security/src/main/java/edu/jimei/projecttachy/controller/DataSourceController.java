package edu.jimei.projecttachy.controller;

import edu.jimei.projecttachy.entity.DataSource;
import edu.jimei.projecttachy.entity.User;
import edu.jimei.projecttachy.repository.UserRepository;
import edu.jimei.projecttachy.service.DataSourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/datasources")
public class DataSourceController {
    @Autowired
    private DataSourceService dataSourceService;
    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public List<DataSource> getAll() {
        return dataSourceService.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DataSource create(@RequestBody DataSource ds) {
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found for email: " + userEmail));
        ds.setUser(user);
        ds.setStatus("Inactive"); // 新建默认状态
        return dataSourceService.save(ds);
    }

    @PutMapping("/{id}")
    public DataSource update(@PathVariable Long id, @RequestBody DataSource ds) {
        ds.setId(id);
        return dataSourceService.save(ds);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        dataSourceService.delete(id);
    }

    @GetMapping("/{id}")
    public DataSource getById(@PathVariable Long id) {
        return dataSourceService.findById(id).orElseThrow();
    }
} 
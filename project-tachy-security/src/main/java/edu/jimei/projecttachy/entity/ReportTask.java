package edu.jimei.projecttachy.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.Instant;

@Entity
@Table(name = "report_tasks")
public class ReportTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "data_source_id", nullable = false)
    private DataSource dataSource;

    private String status; // Completed, Processing, Pending, Failed

    @Column(columnDefinition = "TEXT")
    private String content;

    @CreationTimestamp
    private Instant created;

    private String duration;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public DataSource getDataSource() { return dataSource; }
    public void setDataSource(DataSource dataSource) { this.dataSource = dataSource; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Instant getCreated() { return created; }
    public void setCreated(Instant created) { this.created = created; }
    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
} 
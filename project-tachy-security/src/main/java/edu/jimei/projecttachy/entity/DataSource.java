package edu.jimei.projecttachy.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.Instant;

@Entity
@Table(name = "data_sources")
public class DataSource {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String type; // CSV, API, MySQL, etc.

    @Column(nullable = false)
    private String status; // Active, Inactive, Error

    // @Column
    // private String location; // URL or file path for the data source

    @CreationTimestamp
    private Instant created;

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    // public String getLocation() { return location; }
    // public void setLocation(String location) { this.location = location; }
    public Instant getCreated() { return created; }
    public void setCreated(Instant created) { this.created = created; }
} 
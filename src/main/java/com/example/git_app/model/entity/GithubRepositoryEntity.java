package com.example.git_app.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.Instant;

@NoArgsConstructor
@Getter
@Entity
@Table(
        name = "repositories",
        uniqueConstraints = @UniqueConstraint(columnNames = {"owner", "name"})
)
public class GithubRepositoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String owner;

    @Column(nullable = false)
    private String name;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(length = 2000)
    private String description;

    @Column(name = "clone_url")
    private String cloneUrl;

    @Column(name = "stars_count")
    private Integer starsCount;

    @Column(name = "created_at")
    private Instant createdAt;

    public GithubRepositoryEntity(
            String owner,
            String name,
            String fullName,
            String description,
            String cloneUrl,
            Integer starsCount,
            Instant createdAt
    ) {
        this.owner = owner;
        this.name = name;
        this.fullName = fullName;
        this.description = description;
        this.cloneUrl = cloneUrl;
        this.starsCount = starsCount;
        this.createdAt = createdAt;
    }

    public void updateDetails(String fullName, String description, String cloneUrl, Integer starsCount) {
        this.fullName = fullName;
        this.description = description;
        this.cloneUrl = cloneUrl;
        this.starsCount = starsCount;
    }
}

package com.example.git_app.model.entity;

import com.example.git_app.model.dto.RepositoryDetailsDto;
import com.example.git_app.model.dto.UpdateRepositoryCommand;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@AllArgsConstructor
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

    public static GithubRepositoryEntity create(String owner, String name, RepositoryDetailsDto details) {
        GithubRepositoryEntity e = new GithubRepositoryEntity();
        e.owner = owner;
        e.name = name;
        e.fullName = details.fullName();
        e.description = details.description();
        e.cloneUrl = details.cloneUrl();
        e.starsCount = details.stars();
        e.createdAt = details.createdAt();
        return e;
    }

    public void update(UpdateRepositoryCommand updateRepositoryCommand) {
        this.description = updateRepositoryCommand.description();
        this.cloneUrl = updateRepositoryCommand.cloneUrl();
        this.starsCount = updateRepositoryCommand.stars();
    }
}


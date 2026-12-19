package com.example.git_app.repository;

import com.example.git_app.model.entity.GithubRepositoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RepositoryRepository extends JpaRepository<GithubRepositoryEntity, Long> {

    boolean existsByOwnerAndName(String owner, String name);
    Optional<GithubRepositoryEntity> findByOwnerAndName(String owner, String name);
}
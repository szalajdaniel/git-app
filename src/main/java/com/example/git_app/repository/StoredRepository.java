package com.example.git_app.repository;

import com.example.git_app.model.entity.GithubRepositoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StoredRepository extends JpaRepository<GithubRepositoryEntity, Long> {

    Optional<GithubRepositoryEntity> findByOwnerAndNameIgnoreCase(String owner, String name);
}
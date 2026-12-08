package com.example.git_app.mapper;

import com.example.git_app.model.dto.GithubRepoResponse;
import com.example.git_app.model.dto.RepositoryDetailsDto;
import com.example.git_app.model.entity.GithubRepositoryEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RepositoryMapper {

    @Mapping(source = "stargazersCount", target = "stars")
    RepositoryDetailsDto toDetailsDto(GithubRepoResponse response);

    @Mapping(target = "stars", source = "starsCount")
    RepositoryDetailsDto toDto(GithubRepositoryEntity entity);

}
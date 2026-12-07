package com.example.git_app.mapper;

import com.example.git_app.dto.GithubRepoResponse;
import com.example.git_app.dto.RepositoryDetailsDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RepositoryMapper {

    @Mapping(source = "stargazersCount", target = "stars")
    RepositoryDetailsDto toDetailsDto(GithubRepoResponse response);
}
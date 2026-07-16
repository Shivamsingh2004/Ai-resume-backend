package com.resumeanalyzer.mapper;

import com.resumeanalyzer.dto.ResumeDetailDto;
import com.resumeanalyzer.dto.ResumeDto;
import com.resumeanalyzer.entity.Resume;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ResumeMapper {

    ResumeDto toDto(Resume resume);

    ResumeDetailDto toDetailDto(Resume resume);

    List<ResumeDto> toDtoList(List<Resume> resumes);
}

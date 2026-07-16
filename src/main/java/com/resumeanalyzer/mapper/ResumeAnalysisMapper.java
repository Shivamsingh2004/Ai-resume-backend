package com.resumeanalyzer.mapper;

import com.resumeanalyzer.dto.ResumeAnalysisDto;
import com.resumeanalyzer.entity.ResumeAnalysis;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ResumeAnalysisMapper {

    ResumeAnalysisDto toDto(ResumeAnalysis analysis);

    List<ResumeAnalysisDto> toDtoList(List<ResumeAnalysis> analyses);
}

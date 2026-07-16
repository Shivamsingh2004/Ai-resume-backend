package com.resumeanalyzer.mapper;

import com.resumeanalyzer.dto.ActivityLogDto;
import com.resumeanalyzer.entity.ActivityLog;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ActivityLogMapper {

    ActivityLogDto toDto(ActivityLog activityLog);

    List<ActivityLogDto> toDtoList(List<ActivityLog> activityLogs);
}

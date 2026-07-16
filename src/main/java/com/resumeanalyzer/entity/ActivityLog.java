package com.resumeanalyzer.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "activity_logs")
public class ActivityLog extends BaseEntity {

    @Indexed
    private String userId;

    private String userEmail;

    private String action;

    private String entityType;

    private String entityId;

    private String details;

    private String ipAddress;
}

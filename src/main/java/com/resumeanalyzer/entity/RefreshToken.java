package com.resumeanalyzer.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "refresh_tokens")
public class RefreshToken extends BaseEntity {

    @Indexed(unique = true)
    private String token;

    @Indexed
    private String userId;

    private String userEmail;

    private Instant expiryDate;

    private boolean revoked;

    public boolean isExpired() {
        return Instant.now().isAfter(this.expiryDate);
    }
}

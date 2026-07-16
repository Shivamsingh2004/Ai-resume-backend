package com.resumeanalyzer.util;

import com.resumeanalyzer.exception.StorageException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Slf4j
@Component
public class FileHashGenerator {

    private static final String ALGORITHM = "SHA-256";

    public String generateHash(byte[] fileData) {
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
            byte[] hashBytes = digest.digest(fileData);
            String hash = HexFormat.of().formatHex(hashBytes);
            log.debug("Generated SHA-256 hash: {}...", hash.substring(0, Math.min(hash.length(), 16)));
            return hash;
        } catch (NoSuchAlgorithmException ex) {
            throw new StorageException("SHA-256 algorithm not available", ex);
        }
    }
}

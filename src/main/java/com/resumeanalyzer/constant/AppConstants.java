package com.resumeanalyzer.constant;

public final class AppConstants {

    private AppConstants() {
        // Prevent instantiation
    }

    public static final String API_BASE = "/api/v1";
    public static final String AUTH_URL = API_BASE + "/auth";
    public static final String USERS_URL = API_BASE + "/users";
    public static final String RESUMES_URL = API_BASE + "/resumes";
    public static final String ANALYSIS_URL = API_BASE + "/analysis";
    public static final String ADMIN_URL = API_BASE + "/admin";
    public static final String REPORT_URL = API_BASE + "/report";

    public static final String DEFAULT_SORT_FIELD = "createdAt";
    public static final String DEFAULT_SORT_DIRECTION = "desc";
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;

    public static final long MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024; // 5 MB
    public static final String SYSTEM_USER = "SYSTEM";
}

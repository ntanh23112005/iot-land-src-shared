package com.iot.iotland.common.enums;

public final class ApiPathV2 {
    private ApiPathV2() {
    }

    public static final String VERSION_2 = "/v2"; // version api

    public static final String API = "/api"; // root api

    public static class User {
        public static final String ROOT = API + VERSION_2 + "/users"; // "/api/v2/users"
    }

    public static class Domain {
        public static final String ROOT = API + VERSION_2 + "/domains"; // "/api/v2/domains"
    }

    public static class SensorHistory {
        public static final String ROOT = API + VERSION_2 + "/sensor-history"; // "/api/v2/sensor-history"
    }

    public static class Mobile {
        public static final String BASE = API + VERSION_2 + "/app";

        // Authentication
        public static final String LOGIN = "/auth/login";
        public static final String LOGOUT = "/auth/logout";
        public static final String REFRESH = "/auth/refresh";
        public static final String INFO = "/auth/info";
    }
}

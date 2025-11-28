package com.iot.iotland.common.enums;

public final class ApiPath {
    private ApiPath() {
    }

    public static final String VERSION = "/v1"; // version api

    public static final String API = "/api"; // root api

    public static class User {
        public static final String ROOT = API + VERSION + "/users"; // "/api/v1/users"
        public static final String BY_ID = ROOT + "/{id}";
        public static final String FIND_BY_USERNAME = ROOT + "/username/{username}";
    }

    public static class Domain {
        public static final String ROOT = API + VERSION + "/domains"; // "/api/v1/domains"
        public static final String BY_ID = ROOT + "/{id}";
        // public static final String BY_USER = ROOT + "/user";
    }

    public static class Sensor {
        public static final String ROOT = API + VERSION + "/sensors"; // "/api/v1/sensors"
        public static final String BY_ID = ROOT + "/{id}";
        public static final String BY_LAND_PLOT_ID = ROOT + "/land-plot/{PlotId}";
    }

    public static class LandPlot {
        public static final String ROOT = API + VERSION + "/landplots"; // "/api/v1/landplots"
        public static final String BY_ID = ROOT + "/{id}";
    }
    

    public static class SensorHistory {
        public static final String ROOT = API + VERSION + "/sensor-history"; // "/api/v1/sensor-history"
        public static final String BY_ID = ROOT + "/{id}";
    }

    public static class Mobile {
        public static final String BASE = API + VERSION + "/app";
        
        // Authentication
        public static final String LOGIN = "/auth/login";
        public static final String LOGOUT = "/auth/logout";
        public static final String REFRESH = "/auth/refresh";
        public static final String INFO = "/auth/info";
    }
}

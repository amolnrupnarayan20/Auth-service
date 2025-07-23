package com.security.api.common.constants;

public final class ConfigConstants {

    public ConfigConstants() {
    }

    public static final String REQUEST_MATCHER_AUTH= "/api/v1/auth/**";
    public static final String API_DOCS="/v3/api-docs/**";
    public static final String SWAGGER_UI="/swagger-ui/**";
    public static final String SWAGGER_UI_HTML="/swagger-ui.html";

    public static final String ACTUATOR_HEALTH="/actuator/health";
    public static final String ACTUATOR_INFO ="/actuator/info";
    public static final String ACTUATOR_METRIC ="/actuator/metrics";
    public static final String ACTUATOR_ALL= "/actuator/**";


    public static final String ALLOW_ORIGINS="http://localhost:5173";
    public static final String GET ="GET";
    public static final String POST ="POST";
    public static final String PUT ="PUT";
    public static final String OPTIONS ="OPTIONS";
    public static final String DELETE ="DELETE";



}

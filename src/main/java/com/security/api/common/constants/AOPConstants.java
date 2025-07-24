package com.security.api.common.constants;

public final class AOPConstants {

    AOPConstants() {
    }

    public static final String CONTROLLER_LAYER_EXECUTION = "execution(* com.security.api.controller..*(..))";
    public static final String SERVICE_LAYER_EXECUTION = "execution(* com.security.api.service..*(..))";
    public static final String LOG_ENTRY_TEMPLATE = "Entering {} with args: {}";
    public static final String LOG_SUCCESS_TEMPLATE = "{} completed in {} ms with result: {}";
    public static final String LOG_FAILURE_TEMPLATE = "{} failed after {} ms | Error: {}";
    public static final String SENSITIVE_DATA_REGEX = "(?i)(\"?password\"?\\s*[:=]\\s*)(\"[^\"']*\"|'[^\"']*'|[^,\\s]*)";
    public static final String SENSITIVE_DATA_REPLACEMENT = "$1\"**\"";
    public static final String DATA_SANITIZE_REGEX1 = "(?i)(\"?password\"?\\s*[:=]\\s*)(\"[^\"']*\"|'[^\"']*'|[^,\\s]*)";
    public static final String DATA_SANITIZE_REGEX2 = "$1\"**\"";

}

package com.security.api.common.constants;

public final class AOPConstants {
	
	AOPConstants(){}
	//resultStr = resultStr.replaceAll("(?i)(\"?password\"?\\s*[:=]\\s*)(\"[^\"']*\"|'[^\"']*'|[^,\\s]*)", "$1\"**\"");
	 public static final String DATA_SANITIZE_REGEX1 = "(?i)(\"?password\"?\\s*[:=]\\s*)(\"[^\"']*\"|'[^\"']*'|[^,\\s]*)";
	 public static final String DATA_SANITIZE_REGEX2 = "$1\"**\"";

}

package com.security.api.common.constants;

public class SecurityPackageConstant {

	SecurityPackageConstant(){}
	
	public static final String AUTH_HEADER="Authorization";
	public static final String AUTH_HEADER_STARTWITH="Bearer ";
	public static final String CONTENT_TYPE="application/json";
	public static final String GET_WRITER_STRING ="{\"error\": \"Token has expired\"}";
	public static final String GET_WRITER_INVALID_TOKEN_STRING ="{\"error\": \"Invalid JWT token\"}";
	
	public static final String ROLE ="role";
	
	public static final String USER_EXCEPTION ="User not found with email: ";
	public static final String ROLE_EXCEPTION ="Role not found with id: ";
	
	public static final String ROLE_NAME ="USER";
}

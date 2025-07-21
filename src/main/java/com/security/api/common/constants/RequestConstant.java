package com.security.api.common.constants;

public final class RequestConstant {

    RequestConstant(){
    }

    //For Change Password Request
    public static final String PASSWORD_REQUIRED = "Password is required";
    public static final String PASSWORD_SIZE = "Password must be between 8 and 64 characters";
    public static final String PASSWORD_REGEX = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$#!%*?&])[A-Za-z\\d@$#!%*?&]+$";
    public static final String PASSWORD_REGEX_MESSAGE = "Password must include upper & lowercase letters, a digit, and a special character";

    //For Group Request
    public static final String GROUP_REQUIRED = "Group is required";
    public static final String GROUP_SIZE = "Name should have minimum 2 and maximum 20 letters";
    public static final String GROUP_REGEX = "^(?!_+$)(?=.*[a-zA-Z])[a-zA-Z_]+$";
    public static final String GROUP_REGEX_MESSAGE = "Must include at least one letter; underscores are allowed but not alone";
    public static final String GROUP_DESCRIPTION_REQUIRED = "Description is required";

    //For Login Request
    public static final String EMAIL_REQUIRED = "Email is required";
    public static final String EMAIL_VALIDATION = "Please provide valid email";
    public static final String EMAIL_SIZE = "Email must be at most 100 characters";
    public static final String EMAIL_REGEX = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
    public static final String EMAIL_REGEX_MESSAGE = "Invalid email format for domain";

    //For Role Request
    public static final String ROLE_REQUIRED = "Role is required";
    public static final String ROLE_SIZE = "Name should have minimum 2 and maximum 20 letters";
    public static final String ROLE_REGEX = "^(?!_+$)(?=.*[a-zA-Z])[a-zA-Z_]+$";
    public static final String ROLE_REGEX_MESSAGE = "Must include at least one letter; underscores are allowed but not alone";
    public static final String ROLE_DESCRIPTION_REQUIRED = "Description is required";
    public static final String ROLE_ID_NOT_BLANK = "Role Id cannot be blank or empty";

    //For Register User Request
    public static final String PHONE_REGEX = "^[0-9]{10}$";
    public static final String PHONE_REGEX_MESSAGE = "Must be a valid 10-digit mobile number";
    public static final String COMPANY_NAME_REQUIRED = "Company name is required";
    public static final String COMPANY_NAME_SIZE = "Company name must be between 2 and 100 characters";
    public static final String COMPANY_NAME_REGEX = "^[A-Za-z0-9 &\\-'.]+$";
    public static final String COMPANY_NAME_REGEX_MESSAGE = "Company name can include letters, numbers, spaces, and - & ' . characters only";
    public static final String ADDRESS_REQUIRED = "Address is required";
    public static final String ADDRESS_SIZE = "Address must be between 5 and 250 characters";
    public static final String ADDRESS_REGEX = "^[A-Za-z0-9 ,#'./\\-\\n]+$";
    public static final String ADDRESS_REGEX_MESSAGE = "Address can include letters, numbers, spaces, and , # ' . / - characters only";
    public static final String CITY_NAME_REQUIRED = "City name is required";
    public static final String CITY_NAME_SIZE = "City name must be between 2 and 100 characters";
    public static final String CITY_NAME_REGEX = "^[A-Za-z]+(?:[\\s-][A-Za-z]+)*$";
    public static final String CITY_NAME_REGEX_MESSAGE = "City name can contain only letters, spaces, and hyphens (no digits or special characters)";

}

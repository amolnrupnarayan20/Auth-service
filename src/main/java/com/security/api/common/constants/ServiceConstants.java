package com.security.api.common.constants;

public final class ServiceConstants {

    ServiceConstants(){
    }

    //For User
    public static final String USER_REGISTER_FAILED = "User registration failed.";
    public static final String USER_ALREADY_PRESENT = "User is already present with given mail id.";
    public static final String USER_INVALID_CREDENTIALS = "Invalid username or password.";
    public static final String USER_INVALID_PRINCIPLE = "Unexpected principal type";
    public static final String USER_NOT_APPROVED = "User is not approved by the admin.";
    public static final String USER_NOT_FOUND_WITH_ID = "User not found with ID: ";
    public static final String USER_EMAIL_CANNOT_BE_UPDATED = "You cannot update the email.";
    public static final String USER_NOT_FOUND_CANNOT_DELETE = "Cannot delete. User not found with ID: ";
    public static final String USER_NOT_FOUND = "No users found.";
    public static final String USER_NOT_AUTHORIZED_TO_APPROVE = "You are not authorized to approve or disapprove users.";
    public static final String USER_INVALID_CURRENT_PASSWORD = "Current password is incorrect.";
    public static final String USER_NEW_AND_OLD_PASSWORD_CANNOT_SAME = "Current and new passwords cannot be the same.";
    public static final String USER_NEW_AND_CONFIRM_PASSWORD_CANNOT_SAME = "New password and confirmation do not match.";
    public static final String USER_NOT_AUTHENTICATED = "No authenticated user found";

    //For Role
    public static final String ROLE_ALREADY_PRESENT = "Role is already present.";
    public static final String ROLE_ANONYMOUS = "ROLE_ANONYMOUS";
    public static final String ROLE_NOT_FOUND_WITH_ID = "Role not found with ID: ";
    public static final String ROLE_NOT_FOUND_CANNOT_DELETE = "Cannot delete. Role not found with ID: ";
    public static final String ROLE_NOT_FOUND_FOR_USER = "Cannot delete. Role not found with ID: ";
    public static final String ROLE_INVALID = "Invalid role ID";
    public static final String ROLE_NO_ROLE = "NO_ROLE";
    public static final String ROLE_ALREADY_EXISTS_FOR_GROUP = "Role name '%s' is already in use for this group.";

    //For Group
    public static final String GROUP_ALREADY_PRESENT = "Group is already present";
    public static final String GROUP_NOT_FOUND_WITH_ID = "Group not found with ID: ";
    public static final String GROUP_NOT_FOUND = "Group not found";
    public static final String GROUP_NOT_FOUND_CANNOT_DELETE = "Cannot delete. Group not found with ID: ";

}

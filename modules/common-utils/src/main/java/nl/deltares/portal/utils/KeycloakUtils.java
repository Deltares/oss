package nl.deltares.portal.utils;

import java.io.File;
import java.io.PrintWriter;
import java.util.Map;

public interface KeycloakUtils {

    enum ATTRIBUTES {
        org_address,
        org_city,
        org_country,
        org_name,
        org_postal,
        org_vat,
        org_website,
        org_phone,
        first_name,
        last_name,
        initials,
        email,
        academicTitle,
        jobTitle,
        phone
    }

    boolean isActive();

    String getAvatarPath();

    int callCheckUsersExist(File checkUsersInputFile, PrintWriter nonExistingUsersOutput) throws Exception;

    int downloadInvalidUsers(PrintWriter writer) throws Exception;

    int updateUserProfile(String email, Map<String, String> attributes) throws Exception;

    int updateUserAttributes(String email, Map<String, String> attributes) throws Exception;

    Map<String, String> getUserAttributes(String email) throws Exception;

    Map<String, String> getUserInfo(String email) throws Exception;

    boolean isExistingUsername(String username) throws Exception;

    int registerUserLogin(String email, String siteId) throws Exception;

    int deleteUserWithEmail(String email) throws Exception;

    int deleteUserWithId(String id) throws Exception;

    int resetPassword(String username, String currentPassword, String newPassword) throws Exception;

    String getGroupIdentifier(String groupName) throws Exception;

    Map<String, String> getUserGroups(String keycloakUserId) throws Exception;

    int addUserGroup(String keycloakUserId, String keycloakUserGroupId) throws Exception;

    int removeUserGroup(String keycloakUserId, String keycloakUserGroupId) throws Exception;
}

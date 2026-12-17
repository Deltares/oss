package nl.deltares.portal.utils.impl;

import com.liferay.portal.kernel.json.JSONArray;
import com.liferay.portal.kernel.json.JSONException;
import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.module.configuration.ConfigurationException;
import com.liferay.portal.kernel.module.configuration.ConfigurationProvider;
import com.liferay.portal.kernel.util.PropsUtil;
import nl.deltares.portal.configuration.SiteMapConfiguration;
import nl.deltares.portal.model.newsletters.NewsletterSelection;
import nl.deltares.portal.utils.NewslettersUtils;
import nl.deltares.portal.utils.JsonContentUtils;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.HttpURLConnection;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static nl.deltares.portal.utils.HttpClientUtils.getConnection;
import static nl.deltares.portal.utils.HttpClientUtils.readAll;

@Component(
        immediate = true,
        service = NewslettersUtils.class
)
public class BrevoUtilsImpl implements NewslettersUtils {

    private static final Log LOG = LogFactoryUtil.getLog(BrevoUtilsImpl.class);

    @Reference
    private ConfigurationProvider _configurationProvider;

    private static final String API_KEY = "sendinblue.apikey";
    private static final String API_NAME = "api-key";
    private static final String BASEURL_KEY = "sendinblue.baseurl";
    private static final String FOLDER_ID_KEY = "sendinblue.folderid";
    private String baseApiPath;

    @Override
    public boolean isActive() {
        return PropsUtil.contains(API_KEY);
    }

    @Override
    public List<NewsletterSelection> getNewsletters(String emailAddress) throws IOException {

        HashMap<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put(API_NAME, PropsUtil.get(API_KEY));

        List<NewsletterSelection> newsletterSelections;
        if (showConsentGroups()){
            newsletterSelections = getAvailableConsentGroups(headers);
        } else {
            newsletterSelections = getAvailableNewsletters(headers);
        }

        if (emailAddress != null) setNewsletterSelection(emailAddress, newsletterSelections);
        newsletterSelections.sort(Comparator.comparing(NewsletterSelection::getName));
        return newsletterSelections;
    }

    @Override
    public void updateNewsletters(User user, List<NewsletterSelection> subscriptions) throws Exception {
        JSONObject contactInfo = getContactInfo(user.getEmailAddress());
        if (contactInfo == null) {
            contactInfo = createContact(user);
            addContact(contactInfo);
        }
        if (showConsentGroups()) {
            updateConsentGroups(contactInfo, subscriptions);
        } else {
            updateNewsletters(contactInfo, subscriptions);
        }

    }

    private List<NewsletterSelection> getAvailableConsentGroups(HashMap<String, String> headers){
        List<NewsletterSelection> consentGroups = new ArrayList<>();
        //open connection
        try {
            HttpURLConnection connection = getConnection(getBaseApiPath() + "contacts/consent-groups?limit=50",
                    "GET", headers);
            checkResponse(connection);
            String jsonResponse = readAll(connection);
            final JSONObject jsonObject = JsonContentUtils.parseContent(jsonResponse);
            final JSONArray lists = jsonObject.getJSONArray("consentGroups");
            for (int i = 0; i < lists.length(); i++) {
                final JSONObject list = lists.getJSONObject(i);
                NewsletterSelection subscription = new NewsletterSelection(
                        list.getString("id"),
                        list.getString("name"),
                        list.getString("description"), true);
                consentGroups.add(subscription);
            }
        } catch (Exception e) {
            LOG.warn(String.format("Failed to get consent groups: %s", e.getMessage()));
            return Collections.emptyList();
        }
        return consentGroups;
    }

    private List<NewsletterSelection> getAvailableNewsletters(HashMap<String, String> headers) throws IOException {

        final int[] folderIds = getFolderIds();
        List<NewsletterSelection> newsletters = new ArrayList<>();
        for (int folderId : folderIds) {
            //open connection
            HttpURLConnection connection = getConnection(getBaseApiPath() + "contacts/folders/" + folderId + "/lists?limit=50",
                    "GET", headers);
            checkResponse(connection);
            String jsonResponse = readAll(connection);
            try {
                final JSONObject jsonObject = JsonContentUtils.parseContent(jsonResponse);
                final JSONArray lists = jsonObject.getJSONArray("lists");
                for (int i = 0; i < lists.length(); i++) {
                    final JSONObject list = lists.getJSONObject(i);
                    NewsletterSelection subscription = new NewsletterSelection(list.getString("id"), list.getString("name"));
                    subscription.setSelected(false);
                    newsletters.add(subscription);
                }
            } catch (JSONException e) {
                LOG.warn(String.format("Failed to parse lists from response for folder  %s : %s", Arrays.toString(folderIds), e.getMessage()));
            }

        }
        return newsletters;
    }

    private void updateConsentGroups(JSONObject contactInfo, List<NewsletterSelection> consentGroups) throws IOException {
        JSONObject unlinkGroupObject = JSONFactoryUtil.createJSONObject();
        JSONArray unlinkGroupIds = JSONFactoryUtil.createJSONArray();
        unlinkGroupObject.put("email", unlinkGroupIds);
        JSONObject lingGroupObject = JSONFactoryUtil.createJSONObject();
        JSONArray lingGroupIds = JSONFactoryUtil.createJSONArray();
        lingGroupObject.put("email", lingGroupIds);
        contactInfo.put("unlinkConsentGroupIds", unlinkGroupObject);
        contactInfo.put("consentGroupIds", lingGroupObject);

        for (NewsletterSelection consentGroup : consentGroups) {
            int id = Integer.parseInt(consentGroup.getId());
            if (consentGroup.isSelected()){
                lingGroupIds.put(id);
            } else {
                unlinkGroupIds.put(id);
            }
        }
        updateContact(contactInfo);
    }

    private void updateNewsletters(JSONObject contactInfo, List<NewsletterSelection> subscriptions) throws IOException {

        JSONArray linkListIds = JSONFactoryUtil.createJSONArray();
        contactInfo.put("listIds", linkListIds);
        JSONArray unlinkListIds = JSONFactoryUtil.createJSONArray();
        contactInfo.put("unlinkListIds", unlinkListIds);

        for (NewsletterSelection subscription : subscriptions) {
            int id;
            try {
                id = Integer.parseInt(subscription.getId());
            } catch (NumberFormatException e) {
                LOG.warn(String.format("Invalid newletter id %s: %s", subscription.getId(), e.getMessage()));
                continue;
            }
            if (subscription.isSelected()){
                linkListIds.put(id);
            } else {
                unlinkListIds.put(id);
            }
        }
        updateContact(contactInfo);
    }

    private boolean showConsentGroups() {
        try {
            SiteMapConfiguration configuration = _configurationProvider.getSystemConfiguration(SiteMapConfiguration.class);
            return configuration.showConsentGroups();
        } catch (ConfigurationException e) {
            LOG.warn(e);
            return false;
        }
    }
    private boolean isNewsletterInList(String newsletterId, JSONArray listIds) {
        if (listIds == null) return false;
        for (int i = 0; i < listIds.length(); i++) {
            if (newsletterId.equals(listIds.getString(i))) {
                return true;
            }
        }
        return false;
    }

    private boolean isSubscriptionInConsentGroups(String newsletterId, JSONArray consentGroupIds) {
        if (consentGroupIds == null) return false;
        for (int i = 0; i < consentGroupIds.length(); i++) {
            JSONObject consentGroup = consentGroupIds.getJSONObject(i);
            if (newsletterId.equals(consentGroup.getString("id")) &&
                    consentGroup.getString("status").equals("subscribed")) {
                return true;
            }
        }
        return false;
    }

    private int[] getFolderIds() {
        final String configuredFolderIds;
        if (PropsUtil.contains(FOLDER_ID_KEY)) {
            configuredFolderIds = PropsUtil.get(FOLDER_ID_KEY);
            if (configuredFolderIds.isEmpty()) return new int[0];
        } else {
            return new int[0];
        }
        final String[] ids = configuredFolderIds.split(";");
        final int[] folderIds = new int[ids.length];
        for (int i = 0; i < ids.length; i++) {
            folderIds[i] = Integer.parseInt(ids[i]);
        }
        return folderIds;
    }

    private void setNewsletterSelection(String email, List<NewsletterSelection> allNewsletters) throws IOException {

        final JSONObject contactInfo = getContactInfo(email);
        if (contactInfo == null) return;

        final JSONArray listIds = contactInfo.getJSONArray("listIds");
        final JSONArray consentGroups = contactInfo.getJSONArray("consentGroups");

        allNewsletters.forEach(subscription -> {

            if (subscription.isConsentGroup()){
                subscription.setSelected(
                        isSubscriptionInConsentGroups(subscription.getId(), consentGroups)
                );
            } else {
                subscription.setSelected(
                        isNewsletterInList(subscription.getId(), listIds)
                );
            }
        });
    }

    private void updateContact(JSONObject jsonUser) throws IOException {
        HashMap<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put(API_NAME, PropsUtil.get(API_KEY));
        final String id = jsonUser.getString("id");
        //open connection
        HttpURLConnection connection = getConnection(getBaseApiPath() + "contacts/" + id, "PUT", headers);
        connection.setDoOutput(true);
        try (Writer w = new OutputStreamWriter(connection.getOutputStream(), StandardCharsets.UTF_8)) {
            w.write(jsonUser.toJSONString());
        }
        checkResponse(connection);
    }

    private void addContact(JSONObject jsonUser) throws IOException {
        HashMap<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put(API_NAME, PropsUtil.get(API_KEY));
        //open connection
        HttpURLConnection connection = getConnection(getBaseApiPath() + "contacts", "POST", headers);
        connection.setDoOutput(true);
        try (Writer w = new OutputStreamWriter(connection.getOutputStream(), StandardCharsets.UTF_8)) {
            w.write(jsonUser.toJSONString());
        }
        checkResponse(connection);
    }

    private JSONObject createContact(User user) {

       JSONObject contactInfo = JSONFactoryUtil.createJSONObject();
       final JSONObject jsonAttributes = JSONFactoryUtil.createJSONObject();
       jsonAttributes.put("FIRSTNAME", user.getFirstName());
       jsonAttributes.put("LASTNAME", user.getLastName());
       contactInfo.put("attributes", jsonAttributes);
       contactInfo.put("email", user.getEmailAddress());
       contactInfo.put("emailBlacklisted", false);
       contactInfo.put("smsBlacklisted", false);
       contactInfo.put("updateEnabled", false);
       return contactInfo;
    }

    public static int checkResponse(HttpURLConnection urlConnection) throws IOException {
        int responseCode = urlConnection.getResponseCode();
        if (responseCode > 299) {

            if (responseCode == 404 && userNotFound(urlConnection.getResponseMessage())) {
                return responseCode;
            }
            throw new IOException("Error " + responseCode + ": " + urlConnection.getResponseMessage());
        }
        return responseCode;
    }

    public JSONObject getContactInfo(String emailAddress) throws IOException {

        HashMap<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put(API_NAME, PropsUtil.get(API_KEY));

        //open connection
        HttpURLConnection connection = getConnection(getBaseApiPath() + "contacts/" + URLEncoder.encode(emailAddress, StandardCharsets.UTF_8),
                "GET", headers);

        //get response
        int responseCode = checkResponse(connection);
        if (responseCode == 404) return null; //user not found

        String jsonResponse = readAll(connection);
        //Keycloak wraps all attributes in a json array. we need to remove this
        try {
            return JsonContentUtils.parseContent(jsonResponse);
        } catch (JSONException e) {
            LOG.warn(String.format("Failed to parse contact details response for user %s : %s", emailAddress, e.getMessage()));
        }
        return null;
    }

    private static boolean userNotFound(String responseMessage) {
        try {
            final Map<String, String> jsonToMap = JsonContentUtils.parseJsonToMap(responseMessage);
            return jsonToMap.containsKey("code") && jsonToMap.get("code").equals("document_not_found");
        } catch (JSONException e) {
            return true;
        }

    }

    private String getBaseApiPath() {
        if (baseApiPath != null) return baseApiPath;
        if (!PropsUtil.contains(BASEURL_KEY)) {
            LOG.info(String.format("Missing property %s in portal-ext.properties file", BASEURL_KEY));
            return null;
        }
        baseApiPath = PropsUtil.get(BASEURL_KEY);

        if (baseApiPath.endsWith("/")) {
            return baseApiPath;
        }
        baseApiPath += '/';
        return baseApiPath;
    }

}

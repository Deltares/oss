
package nl.deltares.search.util;

import com.liferay.journal.model.JournalArticleDisplay;
import com.liferay.journal.service.JournalArticleLocalServiceUtil;
import com.liferay.portal.kernel.language.LanguageUtil;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.portlet.LiferayPortletRequest;
import com.liferay.portal.kernel.portlet.PortletRequestModel;
import com.liferay.portal.kernel.service.GroupLocalServiceUtil;
import com.liferay.portal.kernel.service.UserLocalServiceUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.WebKeys;
import nl.deltares.portal.configuration.DSDSiteConfiguration;
import nl.deltares.portal.model.facet.FacetSelection;

import javax.portlet.*;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

public class FacetUtils {
    public static final HashMap<String, String> yesNo = new HashMap<>();

    static {
        yesNo.put("yes", "facet.checkbox.yes");
        yesNo.put("no", "facet.checkbox.no");
    }

    public static String[] getStructureKeys(DSDSiteConfiguration configuration) {
        if (configuration == null) return new String[]{"SESSION"};
        String structureList = configuration.dsdRegistrationStructures();
        if (structureList != null && !structureList.isEmpty()) {
            return StringUtil.split(structureList, ' ');
        }
        return new String[0];
    }

    private static final Log LOG = LogFactoryUtil.getLog(FacetUtils.class);

    public static Map<String, String> getYesNoFieldOptions() {
        return yesNo;
    }

    public static Boolean parseYesNo(String value) {
        switch (value) {
            case "yes":
                return true;
            case "no":
                return false;
            default:
                return null;
        }
    }

    public static String serializeYesNo(boolean value) {
        return value ? "yes" : "no";
    }


    public static Map<String, String> getLanguageFieldValueMap(ActionRequest actionRequest, String fieldName) {

        ThemeDisplay themeDisplay = (ThemeDisplay) actionRequest.getAttribute(WebKeys.THEME_DISPLAY);
        HashMap<String, String> titleMap = new HashMap<>();
        LanguageUtil.getAvailableLocales(themeDisplay.getSiteGroupId()).forEach(locale -> {
            final String value = ParamUtil.getString(actionRequest, fieldName + '_' + locale.toString());
            if (value.isEmpty()) return;
            titleMap.put(locale.toString(), value);
        });
        return titleMap;
    }

    public static JournalArticleDisplay getArticleDisplay(PortletRequest portletRequest, PortletResponse portletResponse,
                                                          String ddmTemplateKey, long groupId, String articleId, ThemeDisplay themeDisplay) {
        JournalArticleDisplay articleDisplay = null;
        try {
            articleDisplay = JournalArticleLocalServiceUtil.getArticleDisplay(
                    groupId, articleId, ddmTemplateKey, "VIEW",
                    themeDisplay.getLanguageId(), 1, new PortletRequestModel(portletRequest, portletResponse),
                    themeDisplay);
        } catch (Exception e) {
            String message = String.format("Error getting article display object for article [%s] with template ID [%s]",
                    articleId, ddmTemplateKey);
            LOG.debug(message, e);
        }
        return articleDisplay;
    }

    public static FacetSelection getFacetSelection(long siteGroupId, ThemeDisplay themeDisplay) {
        FacetSelection defaultFacetSelection = new FacetSelection(themeDisplay.getCompanyId(), themeDisplay.getSiteGroupId(), themeDisplay.getUserId());

        Group selectedSiteGroup = GroupLocalServiceUtil.fetchGroup(siteGroupId);
        if (selectedSiteGroup == null) {
            return defaultFacetSelection;
        }
        long groupId = selectedSiteGroup.getGroupId();
        User user = UserLocalServiceUtil.fetchUserByEmailAddress(selectedSiteGroup.getCompanyId(), themeDisplay.getUser().getEmailAddress());
        if (user == null) {
            return  defaultFacetSelection;
        };
        return new FacetSelection(selectedSiteGroup.getCompanyId(), groupId, user.getUserId());
    }
    /**
     * Find a request parameter in the request string of the search results iterator
     *
     * @param parameterName Parameter name (no namespace)
     * @param request       Portlet request
     * @return parameter if found else null
     */
    public static String getRequestParameter(String parameterName, PortletRequest request) {

        //Does the parameter exist for current namespace
        String searchParam = ParamUtil.getString(request, parameterName, null);
        if (searchParam != null) return searchParam;
        final HttpServletRequest originalHttpServletRequest = ((LiferayPortletRequest) request).getOriginalHttpServletRequest();
        searchParam = originalHttpServletRequest.getParameter(parameterName);
        if (searchParam != null) return searchParam;

        final String pPId = originalHttpServletRequest.getParameter("p_p_id");
        return originalHttpServletRequest.getParameter("_" + pPId + "_" + parameterName);

    }

    public static String getRequestParameter(String portletId, String parameterName, PortletRequest request) {

        //Does the parameter exist for current namespace
        String searchParam = ParamUtil.getString(request, parameterName, null);
        if (searchParam != null) return searchParam;
        final HttpServletRequest originalHttpServletRequest = ((LiferayPortletRequest) request).getOriginalHttpServletRequest();
        return ParamUtil.getString(originalHttpServletRequest, "_" + portletId + "_" + parameterName, null);

    }

    public static void storeInSession(String portletId, String fieldName, Object fieldValue, PortletRequest request) {
        PortletSession portletSession = request.getPortletSession(true);
        portletSession.setAttribute("LIFERAY_SHARED_" + portletId + fieldName, fieldValue, PortletSession.APPLICATION_SCOPE);
    }

    public static Object getFromSession(String portletId, String fieldName, PortletRequest request) {
        PortletSession portletSession = request.getPortletSession(true);
        return portletSession.getAttribute("LIFERAY_SHARED_" + portletId + fieldName, PortletSession.APPLICATION_SCOPE);
    }

    public static void removeFromSession(String portletId, String fieldName, PortletRequest request) {
        PortletSession portletSession = request.getPortletSession();
        portletSession.removeAttribute("LIFERAY_SHARED_" + portletId + fieldName, PortletSession.APPLICATION_SCOPE);
    }
}

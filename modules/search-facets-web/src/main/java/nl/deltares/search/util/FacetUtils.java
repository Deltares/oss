
package nl.deltares.search.util;

import com.liferay.journal.model.JournalArticleDisplay;
import com.liferay.journal.service.JournalArticleLocalServiceUtil;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.portlet.LiferayPortletRequest;
import com.liferay.portal.kernel.portlet.PortletRequestModel;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ParamUtil;
import javax.portlet.PortletRequest;
import javax.portlet.PortletResponse;
import javax.portlet.PortletSession;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

public class FacetUtils {

    private static final Log LOG = LogFactoryUtil.getLog(FacetUtils.class);

    private final static List<String> clearFacetSessionIds = new ArrayList<>();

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
        portletSession.setAttribute("LIFERAY_SHARED_FACET_" + portletId + fieldName, fieldValue, PortletSession.APPLICATION_SCOPE);
    }

    public static Object getFromSession(String portletId, String fieldName, PortletRequest request) {
        PortletSession portletSession = request.getPortletSession(true);
        return portletSession.getAttribute("LIFERAY_SHARED_FACET_" + portletId + fieldName, PortletSession.APPLICATION_SCOPE);
    }

    public static void removeFromSession(String portletId, String fieldName, PortletRequest request) {
        PortletSession portletSession = request.getPortletSession();
        portletSession.removeAttribute("LIFERAY_SHARED_FACET_" + portletId + fieldName, PortletSession.APPLICATION_SCOPE);
    }

    public static void addClearFacetIdentifier(String facetSessionId){
        if (!clearFacetSessionIds.contains(facetSessionId)) {
            clearFacetSessionIds.add(facetSessionId);
        }
    }

    public static void clearFacetSelections(PortletRequest request) {
        for (String id : clearFacetSessionIds) {
            FacetUtils.removeFromSession(id, "", request);
        }
        clearFacetSessionIds.clear();
    }
}

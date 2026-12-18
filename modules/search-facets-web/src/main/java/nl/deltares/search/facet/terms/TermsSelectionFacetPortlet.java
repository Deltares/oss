package nl.deltares.search.facet.terms;

import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.module.configuration.ConfigurationException;
import com.liferay.portal.kernel.module.configuration.ConfigurationProvider;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCPortlet;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.WebKeys;
import nl.deltares.portal.utils.DsdJournalArticleUtils;
import nl.deltares.search.constans.SearchModuleKeys;
import nl.deltares.search.util.FacetUtils;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.portlet.*;
import java.io.IOException;
import java.util.Map;

/**
 * @author allan
 */
@Component(
        configurationPid = "nl.deltares.search.facet.terms.TermsFacetConfiguration",
        immediate = true,
        property = {
                "com.liferay.portlet.css-class-wrapper=portlet-event-facet",
                "com.liferay.portlet.display-category=OSS-search",
                "com.liferay.portlet.header-portlet-css=/css/main.css",
                "com.liferay.portlet.instanceable=true",
                "javax.portlet.display-name=TermsSelectionFacet",
                "javax.portlet.expiration-cache=0",
                "javax.portlet.init-param.template-path=/",
                "javax.portlet.init-param.config-template=/facet/terms/configuration.jsp",
                "javax.portlet.init-param.view-template=/facet/terms/view.jsp",
                "javax.portlet.name=" + SearchModuleKeys.TERMS_SELECTION_FACET_PORTLET,
                "javax.portlet.resource-bundle=content.Language",
                "javax.portlet.security-role-ref=power-user,user",
                "javax.portlet.version=3.0"
        },
        service = Portlet.class
)
public class TermsSelectionFacetPortlet extends MVCPortlet {

    @Override
    public void render(RenderRequest renderRequest, RenderResponse renderResponse) throws IOException, PortletException {

        ThemeDisplay themeDisplay = (ThemeDisplay) renderRequest.getAttribute(WebKeys.THEME_DISPLAY);
        TermsFacetConfiguration configuration = getConfiguration(themeDisplay);
        String picklistExternalIdentifier = configuration.picklistExternalIdentifier();

        //First retrieve from request URL then try from session.
        String selection = (String) FacetUtils.getFromSession(themeDisplay.getPortletDisplay().getId(), picklistExternalIdentifier, renderRequest);
        if (selection != null) {
            renderRequest.setAttribute("selection", selection);
        }

        long siteGroupId = themeDisplay.getSiteGroupId();
        try {
            if (picklistExternalIdentifier != null && !picklistExternalIdentifier.isEmpty()) {
                Map<String, String> picklistFieldOptions = dsdJournalArticleUtils.getPicklistFieldOptions(siteGroupId,
                        picklistExternalIdentifier, themeDisplay.getLocale(), themeDisplay.getUser());
                renderRequest.setAttribute("picklistFieldOptions", picklistFieldOptions);
            }
        } catch (PortalException e){
            throw new PortletException(String.format("Could not get picklist for '%s' : %s", picklistExternalIdentifier, e.getMessage()), e);
        }
        renderRequest.setAttribute("id", picklistExternalIdentifier);
        renderRequest.setAttribute("title", configuration.title());
        renderRequest.setAttribute("darkModus", configuration.darkModus());

        super.render(renderRequest, renderResponse);
    }

    @SuppressWarnings("unused")
    public void submitForm(ActionRequest actionRequest, ActionResponse actionResponse) throws PortletException {
        ThemeDisplay themeDisplay = (ThemeDisplay) actionRequest.getAttribute(WebKeys.THEME_DISPLAY);
        TermsFacetConfiguration configuration = getConfiguration(themeDisplay);
        final String id = configuration.picklistExternalIdentifier();

        String selection = ParamUtil.getString(actionRequest, "terms-selection-facet-" + id);
        if (selection == null || selection.isEmpty()) {
            FacetUtils.removeFromSession(themeDisplay.getPortletDisplay().getId(), id, actionRequest);
        } else {
            FacetUtils.storeInSession(themeDisplay.getPortletDisplay().getId(), id, selection, actionRequest);
            FacetUtils.addClearFacetIdentifier(themeDisplay.getPortletDisplay().getId() + id);
        }
    }

    private TermsFacetConfiguration getConfiguration(ThemeDisplay themeDisplay) throws PortletException {
       return getConfiguration(themeDisplay, themeDisplay.getPortletDisplay().getId());
    }

    private TermsFacetConfiguration getConfiguration(ThemeDisplay themeDisplay, String portletId) throws PortletException {
        try {
            return  _configurationProvider.getPortletInstanceConfiguration(TermsFacetConfiguration.class, themeDisplay.getLayout(), portletId);
        } catch (ConfigurationException e) {
            throw new PortletException(String.format("Could not get configuration : %s", e.getMessage()), e);
        }
    }

    @Reference
    ConfigurationProvider _configurationProvider;

    @Reference
    DsdJournalArticleUtils dsdJournalArticleUtils;


}
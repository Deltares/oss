package nl.deltares.search.facet.terms;

import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.module.configuration.ConfigurationException;
import com.liferay.portal.kernel.module.configuration.ConfigurationProvider;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCPortlet;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.WebKeys;
import nl.deltares.portal.utils.DsdJournalArticleUtils;
import nl.deltares.search.constans.SearchModuleKeys;
import nl.deltares.search.util.FacetUtils;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.portlet.Portlet;
import javax.portlet.PortletException;
import javax.portlet.RenderRequest;
import javax.portlet.RenderResponse;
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
        TermsFacetConfiguration configuration = null;
        try {
            configuration = _configurationProvider.getPortletInstanceConfiguration(TermsFacetConfiguration.class, themeDisplay.getLayout(), themeDisplay.getPortletDisplay().getId());
        } catch (ConfigurationException e) {
            throw new PortletException(String.format("Could not get configuration : %s", e.getMessage()), e);
        }
        String selection = FacetUtils.getRequestParameter("selection-facet-" + configuration.name(), renderRequest);
        if (selection != null) {
            renderRequest.setAttribute("selection", selection);
        }

        String picklistExternalIdentifier = configuration.picklistExternalIdentifier();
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
        renderRequest.setAttribute("name", configuration.name());


        super.render(renderRequest, renderResponse);
    }


    @Reference
    ConfigurationProvider _configurationProvider;

    @Reference
    DsdJournalArticleUtils dsdJournalArticleUtils;

}
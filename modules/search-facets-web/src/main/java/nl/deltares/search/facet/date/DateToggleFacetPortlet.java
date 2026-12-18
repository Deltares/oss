package nl.deltares.search.facet.date;

import com.liferay.portal.kernel.module.configuration.ConfigurationException;
import com.liferay.portal.kernel.module.configuration.ConfigurationProvider;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCPortlet;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.WebKeys;
import nl.deltares.search.constans.SearchModuleKeys;
import nl.deltares.search.util.FacetUtils;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.portlet.*;
import java.io.IOException;

/**
 * @author allan
 */
@Component(
        configurationPid = "nl.deltares.search.facet.date.DateRangeFacetConfiguration",
        immediate = true,
        property = {
                "com.liferay.portlet.css-class-wrapper=portlet-date-range-facet",
                "com.liferay.portlet.display-category=OSS-search",
                "com.liferay.portlet.header-portlet-css=/css/main.css",
                "com.liferay.portlet.header-portlet-javascript=/js/facet_util.js",
                "com.liferay.portlet.instanceable=true",
                "javax.portlet.display-name=Toggle Past-Upcoming Facet",
                "javax.portlet.expiration-cache=0",
                "javax.portlet.init-param.template-path=/",
                "javax.portlet.init-param.config-template=/facet/date/configuration.jsp",
                "javax.portlet.init-param.view-template=/facet/date/datetoggleview.jsp",
                "javax.portlet.name=" + SearchModuleKeys.DATE_TOGGLE_FACET_PORTLET,
                "javax.portlet.resource-bundle=content.Language",
                "javax.portlet.security-role-ref=power-user,user",
                "javax.portlet.version=3.0"
        },
        service = Portlet.class
)
public class DateToggleFacetPortlet extends MVCPortlet {

    @Override
    public void render(RenderRequest renderRequest, RenderResponse renderResponse) throws IOException, PortletException {

        ThemeDisplay themeDisplay = (ThemeDisplay) renderRequest.getAttribute(WebKeys.THEME_DISPLAY);
        // Try to get the start date from the session
        String selection = (String) FacetUtils.getFromSession(themeDisplay.getPortletDisplay().getId(),"dateToggleFacetSelection", renderRequest);

        if (selection == null) {
            //this is the default
            FacetUtils.storeInSession(themeDisplay.getPortletDisplay().getId(),"dateToggleFacetSelection", "upcoming",  renderRequest);
        } else {
            renderRequest.setAttribute("dateToggleFacetSelection", selection);
        }
        DateRangeFacetConfiguration configuration = getConfiguration(themeDisplay);
        renderRequest.setAttribute("darkModus", configuration.darkModus());
        renderRequest.setAttribute("title", configuration.title());

        super.render(renderRequest, renderResponse);
    }

    public void submitForm(ActionRequest actionRequest, ActionResponse actionResponse) {
        ThemeDisplay themeDisplay = (ThemeDisplay) actionRequest.getAttribute(WebKeys.THEME_DISPLAY);
        String selection = ParamUtil.getString(actionRequest, "dateToggleFacetSelection");
        if (selection == null) {
            FacetUtils.removeFromSession(themeDisplay.getPortletDisplay().getId(),"dateToggleFacetSelection", actionRequest);
        } else {
            FacetUtils.storeInSession(themeDisplay.getPortletDisplay().getId(),"dateToggleFacetSelection", selection, actionRequest);
        }

    }

    private DateRangeFacetConfiguration getConfiguration(ThemeDisplay themeDisplay) throws PortletException {
        try {
            return  _configurationProvider.getPortletInstanceConfiguration(DateRangeFacetConfiguration.class, themeDisplay.getLayout(), themeDisplay.getPortletDisplay().getId());
        } catch (ConfigurationException e) {
            throw new PortletException(String.format("Could not get configuration : %s", e.getMessage()), e);
        }
    }
    @Reference
    ConfigurationProvider _configurationProvider;
}
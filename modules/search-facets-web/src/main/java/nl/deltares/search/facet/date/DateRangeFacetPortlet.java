package nl.deltares.search.facet.date;

import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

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
                "javax.portlet.display-name=DateRangeFacet",
                "javax.portlet.expiration-cache=0",
                "javax.portlet.init-param.template-path=/",
                "javax.portlet.init-param.config-template=/facet/date/configuration.jsp",
                "javax.portlet.init-param.view-template=/facet/date/view.jsp",
                "javax.portlet.name=" + SearchModuleKeys.DATE_RANGE_FACET_PORTLET,
                "javax.portlet.resource-bundle=content.Language",
                "javax.portlet.security-role-ref=power-user,user",
                "javax.portlet.version=3.0"
        },
        service = Portlet.class
)
public class DateRangeFacetPortlet extends MVCPortlet {

    private static final Log LOG = LogFactoryUtil.getLog(DateRangeFacetPortlet.class);

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public void submitForm(ActionRequest actionRequest, ActionResponse actionResponse) {

        //Store empty dates. This way we can keep track of user clearing field.
        ThemeDisplay themeDisplay = (ThemeDisplay) actionRequest.getAttribute(WebKeys.THEME_DISPLAY);
        String startDate = ParamUtil.getString(actionRequest, "startDate");
        if (startDate == null) {
            FacetUtils.removeFromSession(themeDisplay.getPortletDisplay().getId(),"startDate", actionRequest);
        } else {
            FacetUtils.storeInSession(themeDisplay.getPortletDisplay().getId(),"startDate", startDate, actionRequest);
            FacetUtils.addClearFacetIdentifier(themeDisplay.getPortletDisplay().getId() + "startDate");
        }

        String endDate = ParamUtil.getString(actionRequest, "endDate");
        if (endDate == null ) {
            FacetUtils.removeFromSession(themeDisplay.getPortletDisplay().getId(),"endDate", actionRequest);
        } else {
            FacetUtils.storeInSession(themeDisplay.getPortletDisplay().getId(),"endDate", endDate, actionRequest);
            FacetUtils.addClearFacetIdentifier(themeDisplay.getPortletDisplay().getId() + "endDate");
        }

    }

    @Override
    public void render(RenderRequest renderRequest, RenderResponse renderResponse) throws IOException, PortletException {

        ThemeDisplay themeDisplay = (ThemeDisplay) renderRequest.getAttribute(WebKeys.THEME_DISPLAY);
        final String portletId = themeDisplay.getPortletDisplay().getId();
        // Try to get the start date from the session
        String startDate = (String) FacetUtils.getFromSession(portletId, "startDate", renderRequest);
        // Try to get the end date from the session
        String endDate = (String) FacetUtils.getFromSession(portletId, "endDate", renderRequest);

        DateRangeFacetConfiguration _configuration;
        try {
            _configuration = _configurationProvider.getPortletInstanceConfiguration(DateRangeFacetConfiguration.class, themeDisplay.getLayout(), portletId);
            if (startDate == null) {
                if (!_configuration.startDate().isEmpty()) {
                    startDate = _configuration.startDate();
                } else if (Boolean.parseBoolean(_configuration.setStartNow())) {
                    startDate = DATE_TIME_FORMATTER.format(LocalDate.now());
                }
                if (startDate != null){
                    FacetUtils.storeInSession(themeDisplay.getPortletDisplay().getId(),"startDate", startDate, renderRequest);
                }
            }
            if (endDate == null) {
                if (!_configuration.endDate().isEmpty()) {
                    endDate = _configuration.endDate();
                    if (endDate != null){
                        FacetUtils.storeInSession(themeDisplay.getPortletDisplay().getId(),"endDate", endDate, renderRequest);
                    }
                }
            }
            renderRequest.setAttribute("darkModus", _configuration.darkModus());
            renderRequest.setAttribute("title", _configuration.title());
        } catch (ConfigurationException e) {
            LOG.warn("Error getting DateRangeFacet configuration!",e);
        }
        if (startDate != null) {
            renderRequest.setAttribute("startDate", startDate);
        }
        if (endDate != null) {
            renderRequest.setAttribute("endDate", endDate);
        }
        super.render(renderRequest, renderResponse);
    }


    private ConfigurationProvider _configurationProvider;

    @Reference
    protected void setConfigurationProvider(ConfigurationProvider configurationProvider) {
        _configurationProvider = configurationProvider;
    }
}
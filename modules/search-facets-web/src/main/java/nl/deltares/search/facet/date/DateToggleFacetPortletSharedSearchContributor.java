package nl.deltares.search.facet.date;

import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.module.configuration.ConfigurationProvider;
import com.liferay.portal.search.web.portlet.shared.search.PortletSharedSearchContributor;
import com.liferay.portal.search.web.portlet.shared.search.PortletSharedSearchSettings;
import nl.deltares.search.constans.SearchModuleKeys;
import nl.deltares.search.facet.DeltaresDdmDateRangeFacet;
import nl.deltares.search.util.FacetUtils;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.portlet.RenderRequest;
import java.text.SimpleDateFormat;
import java.util.Date;

@Component(
        immediate = true,
        property = "javax.portlet.name=" + SearchModuleKeys.DATE_TOGGLE_FACET_PORTLET,
        service = PortletSharedSearchContributor.class
)
public class DateToggleFacetPortletSharedSearchContributor implements PortletSharedSearchContributor {

    @Override
    public void contribute(PortletSharedSearchSettings portletSharedSearchSettings) {

        RenderRequest renderRequest = portletSharedSearchSettings.getRenderRequest();
        String toggleSelection = FacetUtils.getRequestParameter(portletSharedSearchSettings.getPortletId(), "dateToggleFacetSelection", renderRequest);
        if (toggleSelection == null) {
            toggleSelection = (String) FacetUtils.getFromSession(portletSharedSearchSettings.getPortletId(), "dateToggleFacetSelection", renderRequest);
        }
        if (toggleSelection == null) {
            toggleSelection = "upcoming";
        }
        String dateFieldName = "registrationDate";
        try {
            DateRangeFacetConfiguration configuration = _configurationProvider.getPortletInstanceConfiguration(DateRangeFacetConfiguration.class, portletSharedSearchSettings.getThemeDisplay().getLayout(), portletSharedSearchSettings.getPortletId());
            dateFieldName = configuration.termFieldName();
        } catch (Exception e){
            LOG.warn("Error getting DateRangeFacetConfiguration", e);
        }
        SimpleDateFormat searchFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date toggleDate = new Date(System.currentTimeMillis());
        String formatted = searchFormat.format(toggleDate);
        if (toggleSelection.equals("upcoming")) {
            portletSharedSearchSettings.addFacet(new DeltaresDdmDateRangeFacet(dateFieldName,
                    formatted, null,
                    portletSharedSearchSettings.getSearchContext()));
        } else if (toggleSelection.equals("past")) {
            portletSharedSearchSettings.addFacet(new DeltaresDdmDateRangeFacet(dateFieldName,
                    null, formatted,
                    portletSharedSearchSettings.getSearchContext()));
        }
    }

    @Reference
    private ConfigurationProvider _configurationProvider;

    private static final Log LOG = LogFactoryUtil.getLog(DateToggleFacetPortletSharedSearchContributor.class);
}

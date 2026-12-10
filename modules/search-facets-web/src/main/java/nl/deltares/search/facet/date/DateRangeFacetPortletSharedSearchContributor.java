package nl.deltares.search.facet.date;

import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.util.DateUtil;
import com.liferay.portal.search.web.portlet.shared.search.PortletSharedSearchContributor;
import com.liferay.portal.search.web.portlet.shared.search.PortletSharedSearchSettings;
import nl.deltares.search.constans.SearchModuleKeys;
import nl.deltares.search.facet.DeltaresDdmDateRangeFacet;
import nl.deltares.search.util.FacetUtils;
import org.osgi.service.component.annotations.Component;

import javax.portlet.RenderRequest;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Optional;

@Component(
        immediate = true,
        property = "javax.portlet.name=" + SearchModuleKeys.DATE_RANGE_FACET_PORTLET,
        service = PortletSharedSearchContributor.class
)
public class DateRangeFacetPortletSharedSearchContributor implements PortletSharedSearchContributor {

    @Override
    public void contribute(PortletSharedSearchSettings portletSharedSearchSettings) {
        Date startDate = getDateValue(portletSharedSearchSettings, "startDate");
        Date endDate = getDateValue(portletSharedSearchSettings, "endDate");
        String dateFieldName = "registrationDate";  //hardcode not likely to change any time soon.

        if (startDate == null && endDate == null) {
            return;
        }
        SimpleDateFormat searchFormat = new SimpleDateFormat("yyyy-MM-dd");
        String formattedStartDate = startDate == null ? null : searchFormat.format(startDate);
        String formattedEndDate = endDate == null ? null : searchFormat.format(endDate);

        portletSharedSearchSettings.addFacet(new DeltaresDdmDateRangeFacet(dateFieldName,
                formattedStartDate, formattedEndDate,
                portletSharedSearchSettings.getSearchContext()));

    }

    private Date getDateValue(PortletSharedSearchSettings portletSharedSearchSettings, String dateField) {

        Optional<String> optional = portletSharedSearchSettings.getParameterOptional(dateField);
        //check for parameter is in namespace of searchResultsPortlet
        RenderRequest renderRequest = portletSharedSearchSettings.getRenderRequest();
        String dateValue = optional.orElseGet(() -> (String) FacetUtils.getFromSession(
                portletSharedSearchSettings.getPortletId(), dateField, renderRequest));

        if (dateValue == null) {
            //Update value in session for callendar
            FacetUtils.removeFromSession("callendar", dateField, renderRequest);
            return null;
        } else {
            //Update value in session for callendar
            FacetUtils.storeInSession("callendar", dateField, dateValue, renderRequest);
        }

        try {
            Locale locale = portletSharedSearchSettings.getThemeDisplay().getLocale();
            return DateUtil.parseDate("dd-MM-yyyy", dateValue, locale);
        } catch (ParseException e) {
            LOG.warn(String.format("Could not parse configured date %s: %s", dateValue, e.getMessage()), e);
            return null;
        }

    }

    private static final Log LOG = LogFactoryUtil.getLog(DateRangeFacetPortletSharedSearchContributor.class);
}

package nl.deltares.search.facet.terms;

import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.module.configuration.ConfigurationException;
import com.liferay.portal.kernel.module.configuration.ConfigurationProvider;
import com.liferay.portal.search.web.portlet.shared.search.PortletSharedSearchContributor;
import com.liferay.portal.search.web.portlet.shared.search.PortletSharedSearchSettings;
import nl.deltares.portal.utils.DsdJournalArticleUtils;
import nl.deltares.search.constans.SearchModuleKeys;
import nl.deltares.search.util.FacetUtils;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import java.util.Optional;

@Component(
        immediate = true,
        property = {
                "javax.portlet.name=" + SearchModuleKeys.TERMS_SELECTION_FACET_PORTLET
        },
        service = PortletSharedSearchContributor.class
)
public class TermsSelectionFacetPortletSharedSearchContributor implements PortletSharedSearchContributor {

    private static final Log LOG = LogFactoryUtil.getLog(TermsSelectionFacetPortletSharedSearchContributor.class);

    @Override
    public void contribute(PortletSharedSearchSettings portletSharedSearchSettings) {

        TermsFacetConfiguration termsPortletConfiguration;
        try {
            termsPortletConfiguration = _configurationProvider.getPortletInstanceConfiguration(TermsFacetConfiguration.class, portletSharedSearchSettings.getThemeDisplay().getLayout(), portletSharedSearchSettings.getPortletId());
        } catch (ConfigurationException e) {
            throw new RuntimeException(e);
        }
        String id = termsPortletConfiguration.picklistExternalIdentifier();
        //check for parameter is in namespace of searchResultsPortlet
        Optional<String> selectionOptional = portletSharedSearchSettings.getParameterOptional(id);
        //check for parameter is in namespace of searchResultsPortlet
        String selection = selectionOptional.orElseGet(() -> (String) FacetUtils.getFromSession(
                portletSharedSearchSettings.getPortletId(), id, portletSharedSearchSettings.getRenderRequest()));
        if (selection == null || selection.isEmpty()) {
            return;
        }

        String termFieldName = termsPortletConfiguration.termFieldName();
        try {
            _dsdJournalArticleUtils.addTermFacet(portletSharedSearchSettings, termFieldName, selection,
                    false, Boolean.parseBoolean(termsPortletConfiguration.useWildcard()),
                    Boolean.parseBoolean(termsPortletConfiguration.isDdmField()));
        } catch (PortalException e) {
            LOG.warn(e);
        }

    }

    @Reference
    private ConfigurationProvider _configurationProvider;

    @Reference
    private DsdJournalArticleUtils _dsdJournalArticleUtils;
}
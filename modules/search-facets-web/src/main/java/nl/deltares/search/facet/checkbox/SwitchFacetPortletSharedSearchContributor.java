package nl.deltares.search.facet.checkbox;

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

@Component(
        immediate = true,
        property = "javax.portlet.name=" + SearchModuleKeys.SWITCH_FACET_PORTLET,
        service = PortletSharedSearchContributor.class
)
public class SwitchFacetPortletSharedSearchContributor implements PortletSharedSearchContributor {

    private static final Log LOG = LogFactoryUtil.getLog(SwitchFacetPortletSharedSearchContributor.class);

    @Override
    public void contribute(PortletSharedSearchSettings portletSharedSearchSettings) {

        SwitchFacetConfiguration configuration;
        try {
            configuration = _configurationProvider.getPortletInstanceConfiguration(
                    SwitchFacetConfiguration.class, portletSharedSearchSettings.getThemeDisplay().getLayout(), portletSharedSearchSettings.getPortletId());
        } catch (ConfigurationException e) {
            throw new RuntimeException(e);
        }
        String name = "switch-facet-" + configuration.termFieldName();
        String selection = (String) FacetUtils.getFromSession(
                portletSharedSearchSettings.getPortletId(),
                name, portletSharedSearchSettings.getRenderRequest());
        if (selection == null || selection.isEmpty()) {
            return;
        }

        try {
            _dsdJournalArticleUtils.addTermFacet(portletSharedSearchSettings,
                    configuration.termFieldName(), selection,
                    false, Boolean.parseBoolean(configuration.useWildcard()),
                    Boolean.parseBoolean(configuration.isDdmField()));
        } catch (Exception e) {
            LOG.warn(e);
        }
    }

    @Reference
    private ConfigurationProvider _configurationProvider;

    @Reference
    private DsdJournalArticleUtils _dsdJournalArticleUtils;
}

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
        property = "javax.portlet.name=" + SearchModuleKeys.CHECKBOX_FACET_PORTLET,
        service = PortletSharedSearchContributor.class
)
public class CheckboxFacetPortletSharedSearchContributor implements PortletSharedSearchContributor {

    private static final Log LOG = LogFactoryUtil.getLog(CheckboxFacetPortletSharedSearchContributor.class);

    @Override
    public void contribute(PortletSharedSearchSettings portletSharedSearchSettings) {
        CheckboxFacetConfiguration checkboxFacetConfiguration;
        try {
            checkboxFacetConfiguration = _configurationProvider.getPortletInstanceConfiguration(
                    CheckboxFacetConfiguration.class, portletSharedSearchSettings.getThemeDisplay().getLayout(), portletSharedSearchSettings.getPortletId());
        } catch (ConfigurationException e) {
            throw new RuntimeException(e);
        }

        final boolean explicit = Boolean.parseBoolean(checkboxFacetConfiguration.explicitSearch());
        String structureName = checkboxFacetConfiguration.structureName();
        String fieldName = checkboxFacetConfiguration.fieldName();
        String name = structureName + '-' + fieldName; //important to use '-' because this translates to JSP id

        String selection = (String) FacetUtils.getFromSession(portletSharedSearchSettings.getPortletId(),
                name, portletSharedSearchSettings.getRenderRequest());
        if (selection == null || selection.isEmpty()) {
            return; //nothing selected so do not filter.
        }

        try {

            if (explicit) {
                _dsdJournalArticleUtils.addTermFacet(portletSharedSearchSettings,
                        fieldName, selection, false, false, true);
            } else {
                //Exclude to opposite
                boolean option = Boolean.parseBoolean(selection);
                _dsdJournalArticleUtils.addTermFacet(portletSharedSearchSettings,
                        fieldName, Boolean.toString(!option), true, false, true);
            }
        } catch (Exception e) {
            LOG.warn(e);
        }

    }

    @Reference
    private ConfigurationProvider _configurationProvider;

    @Reference
    private DsdJournalArticleUtils _dsdJournalArticleUtils;
}

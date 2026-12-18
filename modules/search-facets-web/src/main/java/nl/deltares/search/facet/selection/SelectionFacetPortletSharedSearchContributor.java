package nl.deltares.search.facet.selection;

import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.search.web.portlet.shared.search.PortletSharedSearchContributor;
import com.liferay.portal.search.web.portlet.shared.search.PortletSharedSearchSettings;
import nl.deltares.portal.utils.DeltaresCacheUtils;
import nl.deltares.portal.utils.DsdJournalArticleUtils;
import nl.deltares.search.constans.SearchModuleKeys;
import nl.deltares.search.util.FacetUtils;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import java.util.Locale;
import java.util.Map;

@Component(
        immediate = true,
        property = "javax.portlet.name=" + SearchModuleKeys.SELECTION_FACET_PORTLET,
        service = PortletSharedSearchContributor.class
)
public class SelectionFacetPortletSharedSearchContributor implements PortletSharedSearchContributor {

    private static final Log LOG = LogFactoryUtil.getLog(SelectionFacetPortletSharedSearchContributor.class);

    @Reference
    private DeltaresCacheUtils deltaresCacheUtils;

    @Override
    public void contribute(PortletSharedSearchSettings portletSharedSearchSettings) {

        String portletConfigCacheId = deltaresCacheUtils.getPortletConfigCacheId(
                portletSharedSearchSettings.getPortletId(),
                portletSharedSearchSettings.getThemeDisplay());
        final Map<String, Object> portalCache = deltaresCacheUtils.findPortletConfig(portletConfigCacheId);

        if (portalCache == null) {
            return;
        }
        final String structureName = (String) portalCache.get("structureName");
        final String fieldName = (String) portalCache.get("fieldName");
        final String name = (String) portalCache.get("name");
        final Long groupId = (Long) portalCache.get("groupId");
        final Locale siteDefaultLocale = (Locale) portalCache.get("siteDefaultLocale");

        //check for parameter is in namespace of searchResultsPortlet
        String selection = (String) FacetUtils.getFromSession(
                portletSharedSearchSettings.getPortletId(), name, portletSharedSearchSettings.getRenderRequest());
        if (selection == null || selection.isEmpty()) {
            return;
        }
        try {
            _dsdJournalArticleUtils.addTermFacet(portletSharedSearchSettings,
                    fieldName, selection, false, false, true);
        } catch (Exception ex) {
            LOG.warn(ex);
        }

    }

    @Reference
    private DsdJournalArticleUtils _dsdJournalArticleUtils;

}

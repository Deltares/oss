package nl.deltares.search.facet.program;

import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.model.CompanyModel;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.module.configuration.ConfigurationException;
import com.liferay.portal.kernel.module.configuration.ConfigurationProvider;
import com.liferay.portal.kernel.service.CompanyLocalServiceUtil;
import com.liferay.portal.kernel.service.UserLocalServiceUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.search.web.portlet.shared.search.PortletSharedSearchContributor;
import com.liferay.portal.search.web.portlet.shared.search.PortletSharedSearchSettings;
import nl.deltares.portal.utils.DsdJournalArticleUtils;
import nl.deltares.portal.utils.DsdSessionUtils;
import nl.deltares.search.constans.SearchModuleKeys;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component(
        immediate = true,
        property = "javax.portlet.name=" + SearchModuleKeys.USER_PROGRAM_FACET_PORTLET,
        service = PortletSharedSearchContributor.class
)
public class UserProgramFacetPortletSharedContributor implements PortletSharedSearchContributor {
    @Override
    public void contribute(PortletSharedSearchSettings portletSharedSearchSettings) {

        ThemeDisplay themeDisplay = portletSharedSearchSettings.getThemeDisplay();
        User user = themeDisplay.getUser();
        List<Long> companyIds = CompanyLocalServiceUtil.getCompanies().stream().map(CompanyModel::getCompanyId).collect(Collectors.toList());
        boolean showAuthorRegistrations;
        try {
            UserProgramFacetConfiguration configuration = _configurationProvider.getPortletInstanceConfiguration(UserProgramFacetConfiguration.class, portletSharedSearchSettings.getThemeDisplay().getLayout(), portletSharedSearchSettings.getPortletId());
            showAuthorRegistrations = Boolean.parseBoolean(configuration.showAuthorRegistrations());
        } catch (ConfigurationException e) {
            throw new RuntimeException(e);
        }
        try {
            List<String> entryClassPKs = new ArrayList<>();

            for (Long companyId : companyIds) {
                User companyUser = UserLocalServiceUtil.fetchUserByScreenName(companyId, user.getScreenName());
                if (companyUser == null) {
                    continue;
                }

                if (showAuthorRegistrations) {
                    entryClassPKs.addAll(_dsdSessionUtils.getResourceIdsByAuthor(companyUser.getUserId())
                            .stream()
                            .map(String::valueOf)
                            .collect(Collectors.toList()));
                } else {
                    entryClassPKs.addAll(_dsdSessionUtils.getResourceIdsByUser(companyUser.getUserId())
                            .stream()
                            .map(String::valueOf)
                            .collect(Collectors.toList()));
                }
            }
            _dsdJournalArticleUtils.addTermsFacet(portletSharedSearchSettings, "entryClassPK", entryClassPKs.toArray(new String[0]), false, false);
        } catch (Exception e) {
            LOG.debug("Could not get registrations for user [" + user.getEmailAddress() + "]", e);
        }
    }

    @Reference
    private DsdSessionUtils _dsdSessionUtils;

    private ConfigurationProvider _configurationProvider;

    @Reference
    private DsdJournalArticleUtils _dsdJournalArticleUtils;

    @Reference
    protected void setConfigurationProvider(ConfigurationProvider configurationProvider) {
        _configurationProvider = configurationProvider;
    }

    private static final Log LOG = LogFactoryUtil.getLog(UserProgramFacetPortletSharedContributor.class);
}

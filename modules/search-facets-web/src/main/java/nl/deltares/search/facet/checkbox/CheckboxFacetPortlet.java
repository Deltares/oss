package nl.deltares.search.facet.checkbox;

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
        configurationPid = "nl.deltares.search.facet.checkbox.CheckboxFacetConfiguration",
        immediate = true,
        property = {
                "com.liferay.portlet.css-class-wrapper=portlet-checkbox-facet",
                "com.liferay.portlet.display-category=OSS-search",
                "com.liferay.portlet.header-portlet-css=/css/main.css",
                "com.liferay.portlet.instanceable=true",
                "javax.portlet.display-name=CheckboxFacet",
                "javax.portlet.expiration-cache=0",
                "javax.portlet.init-param.template-path=/",
                "javax.portlet.init-param.config-template=/facet/checkbox/configuration.jsp",
                "javax.portlet.init-param.view-template=/facet/checkbox/view.jsp",
                "javax.portlet.name=" + SearchModuleKeys.CHECKBOX_FACET_PORTLET,
                "javax.portlet.resource-bundle=content.Language",
                "javax.portlet.security-role-ref=power-user,user",
                "javax.portlet.version=3.0"
        },
        service = Portlet.class
)
public class CheckboxFacetPortlet extends MVCPortlet {

    @SuppressWarnings("unused")
    public void submitForm(ActionRequest actionRequest, ActionResponse actionResponse) throws PortletException {
        ThemeDisplay themeDisplay = (ThemeDisplay) actionRequest.getAttribute(WebKeys.THEME_DISPLAY);
        CheckboxFacetConfiguration configuration = getConfiguration(themeDisplay);
        String name = configuration.structureName() + '-' + configuration.fieldName();
        String selection = ParamUtil.getString(actionRequest, "checkbox-facet-" + name);
        if (selection == null || selection.isEmpty()) {
            FacetUtils.removeFromSession(themeDisplay.getPortletDisplay().getId(), name, actionRequest);
        } else {
            FacetUtils.storeInSession(themeDisplay.getPortletDisplay().getId(), name, selection, actionRequest);
            FacetUtils.addClearFacetIdentifier(themeDisplay.getPortletDisplay().getId() + name);
        }
    }

    @Override
    public void render(RenderRequest renderRequest, RenderResponse renderResponse) throws PortletException, IOException {

        ThemeDisplay themeDisplay = (ThemeDisplay) renderRequest.getAttribute(WebKeys.THEME_DISPLAY);
        CheckboxFacetConfiguration configuration = getConfiguration(themeDisplay);

        final boolean visible = Boolean.parseBoolean(configuration.visible());
        renderRequest.setAttribute("visible", configuration.visible());
        renderRequest.setAttribute("term", configuration.fieldName());
        String name = configuration.structureName() + '-' + configuration.fieldName();
        if (visible) {
            renderRequest.setAttribute("title", configuration.title());
            renderRequest.setAttribute("name", name);
            String selection = (String) FacetUtils.getFromSession(themeDisplay.getPortletDisplay().getId(), name, renderRequest);
            renderRequest.setAttribute("selection", selection);
        } else {
            renderRequest.setAttribute(WebKeys.PORTLET_CONFIGURATOR_VISIBILITY, false);
            renderRequest.setAttribute("selection", configuration.defaultValue());
            FacetUtils.storeInSession(themeDisplay.getPortletDisplay().getId(), name, configuration.defaultValue(), renderRequest);
        }
        super.render(renderRequest, renderResponse);
    }

    private CheckboxFacetConfiguration getConfiguration(ThemeDisplay themeDisplay) throws PortletException {

        final String portletId = themeDisplay.getPortletDisplay().getId();
        try {
            return _configurationProvider.getPortletInstanceConfiguration(
                    CheckboxFacetConfiguration.class, themeDisplay.getLayout(), portletId);
        } catch (ConfigurationException e) {
            throw new PortletException(String.format("Could not get configuration for portlet '%s': %s", portletId, e.getMessage()), e);
        }
    }

    @Reference
    private ConfigurationProvider _configurationProvider;
}
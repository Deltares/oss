package nl.deltares.useraccount.portlet;

import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCPortlet;
import com.liferay.portal.kernel.servlet.SessionErrors;
import com.liferay.portal.kernel.servlet.SessionMessages;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.WebKeys;
import nl.deltares.portal.model.newsletters.NewsletterSelection;
import nl.deltares.portal.utils.NewslettersUtils;
import nl.deltares.useraccount.constants.UserProfilePortletKeys;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.portlet.*;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * @author rooij_e
 */
@Component(
        immediate = true,
        property = {
                "javax.portlet.version=3.0",
                "com.liferay.portlet.display-category=OSS-account",
                "com.liferay.portlet.header-portlet-css=/css/main.css",
                "com.liferay.portlet.instanceable=false",
                "javax.portlet.display-name=Newsletters",
                "javax.portlet.init-param.template-path=/",
                "javax.portlet.init-param.view-template=/newsletters/newsletters.jsp",
                "javax.portlet.name=" + UserProfilePortletKeys.NEWSLETTERS,
                "javax.portlet.resource-bundle=content.Language",
                "javax.portlet.security-role-ref=power-user,user"
        },
        service = Portlet.class
)
public class NewslettersPortlet extends MVCPortlet {

    @Reference
    private NewslettersUtils newsletterUtils;

    @Override
    public void render(RenderRequest request, RenderResponse response) throws IOException, PortletException {
        ThemeDisplay themeDisplay = (ThemeDisplay) request.getAttribute(WebKeys.THEME_DISPLAY);
        User user = themeDisplay.getUser();
        if (!user.isGuestUser() && user.isActive()) {

            try {
                final List<NewsletterSelection> mailings = newsletterUtils.getNewsletters(user.getEmailAddress());;
                request.setAttribute("newsletters", mailings);
            } catch (Exception e) {
                SessionErrors.add(request, "update-newsletter-failed", "Error reading newsletters: " + e.getMessage());
                request.setAttribute("newsletters", Collections.emptyList());
            }

            super.render(request, response);
        }
    }

    /**
     * Save user attributes to database
     *
     * @param actionRequest  Save action
     * @param actionResponse Save response
     */
    @SuppressWarnings("unused")
    public void saveNewsletters(ActionRequest actionRequest, ActionResponse actionResponse) {

        ThemeDisplay themeDisplay = (ThemeDisplay) actionRequest.getAttribute(WebKeys.THEME_DISPLAY);
        User user = themeDisplay.getUser();

        List<NewsletterSelection> selectedNewsletters;
        try {
            selectedNewsletters = getSelectedNewsletters(actionRequest);
        } catch (Exception e) {
            SessionErrors.add(actionRequest, "update-newsletter-failed", e.getMessage());
            return;
        }

        try {
            newsletterUtils.updateNewsletters(user, selectedNewsletters);
            SessionMessages.add(actionRequest, "update-newsletter-success");
        } catch (Exception e) {
            SessionErrors.add(actionRequest, "update-newsletter-failed", e.getMessage());
        }

    }

    private List<NewsletterSelection> getSelectedNewsletters(ActionRequest actionRequest) throws Exception {

        final List<NewsletterSelection> allNewsletters = newsletterUtils.getNewsletters(null); //get list of all subscriptions
        for (NewsletterSelection mailing : allNewsletters) {
            final String id = mailing.getId();
            final boolean selected = ParamUtil.getBoolean(actionRequest, "selected_" + id, false);
            mailing.setSelected(selected);
        }
        return allNewsletters;
    }


}
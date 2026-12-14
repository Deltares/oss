package nl.deltares.forms.internal;

import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.util.ParamUtil;
import nl.deltares.portal.model.newsletters.NewsletterSelection;
import nl.deltares.portal.utils.NewslettersUtils;

import javax.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.List;

public class NewslettersDisplayContext {

    private static final Log LOG = LogFactoryUtil.getLog(NewslettersDisplayContext.class);

    private final NewslettersUtils _newslettersUtil;
    private final User _user;

    public NewslettersDisplayContext(User user, NewslettersUtils newslettersUtil) {

        _newslettersUtil = newslettersUtil;
        _user = user;

    }

    public List<NewsletterSelection> getSubscriptions() {
        try {
            return _newslettersUtil.getNewsletters(_user.getEmailAddress());
        } catch (Exception e) {
            LOG.warn("Error retrieving newsletters: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public void storeNewsletterInfo(HttpServletRequest httpServletRequest) {

        try {
            List<NewsletterSelection> subscriptions = _newslettersUtil.getNewsletters(null);
            subscriptions.forEach(subscription -> {
                String mailingId = subscription.getId();
                final String selected = ParamUtil.getString(httpServletRequest, "newsletter-" + mailingId, "false");
                boolean bSelected = Boolean.parseBoolean(selected);
                subscription.setSelected(bSelected);
            });
            _newslettersUtil.updateNewsletters(_user, subscriptions);
        } catch (Exception e) {
            LOG.warn(String.format("Failed to update subscriptions for user %s: %s", _user.getEmailAddress(), e.getMessage()));
        }
    }
}

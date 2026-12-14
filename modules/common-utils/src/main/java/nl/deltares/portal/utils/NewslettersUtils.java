package nl.deltares.portal.utils;

import com.liferay.portal.kernel.model.User;
import nl.deltares.portal.model.newsletters.NewsletterSelection;

import java.util.List;

public interface NewslettersUtils {

    boolean isActive();

    List<NewsletterSelection> getNewsletters(String emailAddress) throws Exception;

    void updateNewsletters(User user, List<NewsletterSelection> subscriptions) throws Exception;
}

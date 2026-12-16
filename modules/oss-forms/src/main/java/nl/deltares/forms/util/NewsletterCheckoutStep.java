package nl.deltares.forms.util;

import com.liferay.commerce.product.display.context.helper.CPRequestHelper;
import com.liferay.frontend.taglib.servlet.taglib.util.JSPRenderer;
import com.liferay.portal.kernel.servlet.SessionErrors;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.Portal;
import nl.deltares.forms.constants.CheckoutWebKeys;
import nl.deltares.forms.exception.RegistrationFormException;
import nl.deltares.forms.internal.NewslettersDisplayContext;
import nl.deltares.portal.utils.NewslettersUtils;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.portlet.ActionRequest;
import javax.portlet.ActionResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Collections;

@Component(
        property = {
                "checkout.step.name=" + NewsletterCheckoutStep.NAME,
                "checkout.step.order:Integer=20"
        },
        service = DeltaresCheckoutStep.class
)
public class NewsletterCheckoutStep extends BaseCheckoutStep {

    public static final String NAME = "newsletter-info";

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public void processAction(ActionRequest actionRequest, ActionResponse actionResponse) throws Exception {

        HttpServletRequest httpServletRequest = _portal.getHttpServletRequest(actionRequest);
        CPRequestHelper cpRequestHelper = new CPRequestHelper(httpServletRequest);
        ThemeDisplay _themeDisplay = cpRequestHelper.getThemeDisplay();

        NewslettersDisplayContext _newslettersDisplayContext = new NewslettersDisplayContext(
                _themeDisplay.getUser(), _newslettersUtil);
        try {
            _newslettersDisplayContext.storeNewsletterInfo(httpServletRequest);
        } catch (Exception e) {
            SessionErrors.add(httpServletRequest, RegistrationFormException.class,
                    Collections.singletonList(new RegistrationFormException(e.getMessage())));
        }
    }

    @Override
    public void render(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) throws Exception {

        CPRequestHelper cpRequestHelper = new CPRequestHelper(httpServletRequest);
        ThemeDisplay _themeDisplay = cpRequestHelper.getThemeDisplay();
        NewslettersDisplayContext _newslettersDisplayContext = new NewslettersDisplayContext(
                _themeDisplay.getUser(), _newslettersUtil);
        httpServletRequest.setAttribute(CheckoutWebKeys.CHECKOUT_STEP_DISPLAY_CONTEXT, _newslettersDisplayContext);

        _jspRenderer.renderJSP(
                httpServletRequest, httpServletResponse,
                "/registration2.0/newsletter-info.jsp");
    }

    @Reference
    private Portal _portal;

    @Reference
    private JSPRenderer _jspRenderer;

    @Reference
    private NewslettersUtils _newslettersUtil;

}

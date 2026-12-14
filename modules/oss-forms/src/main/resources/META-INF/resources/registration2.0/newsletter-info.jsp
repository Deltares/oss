<%@ include file="init.jsp" %>
<div class="prose prose--app">
<h3><liferay-ui:message key="registrationform.newsletter.information"/></h3>
<h4><liferay-ui:message key="registrationform.newsletter.information.sub"/></h4>
</div>
<br/>
<%
    NewslettersDisplayContext displayContext = (NewslettersDisplayContext) request.getAttribute(CheckoutWebKeys.CHECKOUT_STEP_DISPLAY_CONTEXT);
    List<NewsletterSelection> newsletterSelections = displayContext.getSubscriptions();

    for (NewsletterSelection newsletterSelection : newsletterSelections) {

        final Boolean selected = newsletterSelection.isSelected();
        final String name = newsletterSelection.getName();
        final String id = "newsletter-" + newsletterSelection.getId();
%>
<div class="form-group-autofit">
    <aui:input
            name ="<%= id %>"
            label="<%= name %>"
            helpMessage="<%= newsletterSelection.getDescription() %>"
            inlineLabel="right"
            type="toggle-switch"
            checked="<%=selected%>" />
</div>
<%
    }
%>

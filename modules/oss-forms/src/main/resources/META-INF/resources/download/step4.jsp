<div class="row">
    <span>
        <p>
            <liferay-ui:message key="dsd.registration.step4.newsletter.register"/>:
        </p>
    </span>
</div>
<%
    for (NewsletterSelection newsletterSelection : newsletterSelections) {
        final String name = newsletterSelection.getName();
        final String id = "subscription-" + newsletterSelection.getId();
%>
    <div class="row">
        <div class="float-left w-100">
            <aui:input
                    name="<%=id%>"
                    label="<%=name%>"
                    inlineLabel="right"
                    type="toggle-switch"
                    helpMessage="<%=newsletterSelection.getDescription()%>"
                    checked="<%=newsletterSelection.isSelected()%>"
            />
        </div>
    </div>
<%
    }
%>
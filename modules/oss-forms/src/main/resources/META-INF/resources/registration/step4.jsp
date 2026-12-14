<%--@elvariable id="attributes" type="java.util.Map"--%>
<c:if test="${not empty attributes}">
    <c:set var="remarks" value='<%= attributes.get("remarks") %>'/>
</c:if>
<div class="row">
    <span>
        <liferay-ui:message key="dsd.registration.step4.relevant.information"/>
        <p>
            <liferay-ui:message key="dsd.registration.step4.newsletter.register"/>:
        </p>
    </span>
</div>
<%
    for (NewsletterSelection newsletterSelection : newsletterSelections) {
        final String name = newsletterSelection.getName();
        final String id = "newsletter-" + newsletterSelection.getId();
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
<div class="row">
    <span>
        <liferay-ui:message key="dsd.registration.step4.remarks"/>
    </span>
    <div class="float-left w-100">
            <aui:input
                    name="remarks_registration"
                    label=""
                    type="textarea"
                    maxLength="255"
                    resizable="false"
                    value="${remarks}" >
                <aui:validator name="maxLength">255</aui:validator>
            </aui:input>
    </div>
</div>

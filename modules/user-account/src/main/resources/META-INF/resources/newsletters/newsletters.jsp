<%@ page import="com.liferay.portal.kernel.language.LanguageUtil" %>
<%@ page import="com.liferay.portal.kernel.servlet.SessionErrors" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<%@ taglib uri="http://xmlns.jcp.org/portlet_3_0" prefix="portlet" %>

<%@ taglib uri="http://liferay.com/tld/aui" prefix="aui" %>
<%@ taglib uri="http://liferay.com/tld/portlet" prefix="liferay-portlet" %>
<%@ taglib uri="http://liferay.com/tld/theme" prefix="liferay-theme" %>
<%@ taglib uri="http://liferay.com/tld/ui" prefix="liferay-ui" %>

<liferay-theme:defineObjects/>

<portlet:defineObjects/>

<portlet:renderURL var="viewURL">
    <portlet:param name="mvcPath" value="/newsletters/newsletters.jsp"/>
</portlet:renderURL>

<portlet:actionURL name="saveNewsletters" var="saveURL"/>

<liferay-ui:success key="update-newsletter-success" >
    <liferay-ui:message key="update.newsletter.success"/>
</liferay-ui:success>

<liferay-ui:error key="update-newsletter-failed">
    <liferay-ui:message key="update.newsletter.failed"
                        arguments='<%= SessionErrors.get(liferayPortletRequest, "update-newsletter-failed") %>'/>
</liferay-ui:error>

<aui:form name="saveNewsletters" action="<%=saveURL%>">
    <jsp:useBean id="newsletters" type="java.util.List" scope="request"/>

    <liferay-ui:search-container id="tableResults"
                                 emptyResultsMessage='<%=LanguageUtil.get(locale, "no-newsletter-records")%>'
                                 total="<%=newsletters.size()%>" cssClass="newsletter-table">
        <liferay-ui:search-container-results results="<%= newsletters %>"/>

        <liferay-ui:search-container-row
                className="nl.deltares.portal.model.newsletters.NewsletterSelection"
                modelVar="entry"
        >
            <liferay-ui:search-container-column-jsp path="/newsletters/newsletterInfo.jsp" cssClass="col-4" />
            <liferay-ui:search-container-column-text cssClass="col-1" >
                <aui:input
                        name="selected_${entry.getId()}"
                        label=""
                        inlineLabel="left"
                        type="toggle-switch"
                        changesContext=""
                        cssClass=""
                        checked="${entry.isSelected()}" onChange="submit()"/>
            </liferay-ui:search-container-column-text>

        </liferay-ui:search-container-row>
        <liferay-ui:search-iterator/>
    </liferay-ui:search-container>
</aui:form>
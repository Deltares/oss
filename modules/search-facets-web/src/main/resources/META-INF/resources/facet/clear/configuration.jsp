<%@ page import="com.liferay.portal.kernel.util.Constants" %>
<%@ page import="nl.deltares.search.facet.clear.ClearFacetConfiguration" %>
<%@ include file="/META-INF/resources/init.jsp" %>

<%

    ClearFacetConfiguration configuration =
            (ClearFacetConfiguration)
                    request.getAttribute(ClearFacetConfiguration.class.getName());

    String caption = "";
    if (Validator.isNotNull(configuration)){
        caption = portletPreferences.getValue("caption", configuration.caption());
    }
%>

<liferay-portlet:actionURL
        portletConfiguration="<%= true %>"
        var="configurationActionURL"
/>

<liferay-portlet:renderURL
        portletConfiguration="<%= true %>"
        var="configurationRenderURL"
/>

<aui:form action="<%= configurationActionURL %>" method="post" name="fm">
    <aui:input
            name="<%= Constants.CMD %>"
            type="hidden"
            value="<%= Constants.UPDATE %>"
    />

    <aui:input
            name="redirect"
            type="hidden"
            value="<%= configurationRenderURL %>"
    />

    <aui:fieldset>

        <aui:input
                label="Set button caption"
                name="caption"
                value='<%= caption %>'
        >
        </aui:input>

    </aui:fieldset>

    <aui:button-row>
        <aui:button type="submit"></aui:button>
    </aui:button-row>
</aui:form>

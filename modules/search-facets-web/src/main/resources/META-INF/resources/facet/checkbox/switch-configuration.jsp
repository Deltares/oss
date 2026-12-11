<%@ page import="com.liferay.portal.kernel.util.Constants" %>
<%@ page import="com.liferay.portal.kernel.util.Validator" %>
<%@ page import="nl.deltares.search.facet.checkbox.SwitchFacetConfiguration" %>
<%@ include file="/META-INF/resources/init.jsp" %>

<%

    SwitchFacetConfiguration configuration =
            (SwitchFacetConfiguration)
                    renderRequest.getAttribute(SwitchFacetConfiguration.class.getName());

    String termFieldName = null;
    String termValue = null;
    String isDdmField = null;
    String useWildcard = "";
    String title = "";
    String inlineTitle = "";
    String visible = "";
    if (Validator.isNotNull(configuration)){
        termFieldName = portletPreferences.getValue("termFieldName", configuration.termFieldName());
        termValue = portletPreferences.getValue("termValue", configuration.termValue());
        isDdmField = portletPreferences.getValue("isDdmField", configuration.isDdmField());
        useWildcard = portletPreferences.getValue("useWildcard", configuration.useWildcard());
        title = portletPreferences.getValue("title", configuration.title());
        inlineTitle = portletPreferences.getValue("inlineTitle", configuration.inlineTitle());
        visible = portletPreferences.getValue("visible", configuration.visible());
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
                name="visible"
                label="Show portlet"
                type="checkbox"
                value='<%= visible %>'
        >
        </aui:input>

        <aui:input
                label="Term field name"
                name="termFieldName"
                helpMessage="Term field name of the articles to retrieve"
                value='<%= termFieldName %>'
        >
        </aui:input>

        <aui:input
                label="Term value"
                name="termValue"
                helpMessage="Term value of the articles to retrieve"
                value='<%= termValue %>'
        >
        </aui:input>

        <aui:input
                label="Use wildcard"
                name="useWildcard"
                helpMessage="Does the Term value contain wildcards? If true, the term value will be used as is, if false, the term value will be wrapped in asterisks to match any term containing the value."
                value='<%= useWildcard %>'
                type="toggle-switch"
        >
        </aui:input>

        <aui:input
                name="isDdmField"
                label="Is this a Ddm Field"
                type="toggle-switch"
                value='<%= isDdmField %>'
        >
        </aui:input>

        <aui:input
                label="title"
                name='title'
                value='<%= title %>'
        >
        </aui:input>
        <aui:select
                name="inlineTitle"
                type="select"
                cssClass='select'
                label="Inline Title"  value="<%= inlineTitle %>">
            <aui:option value="" label ="Top" />
            <aui:option value="left" label ="Left" />
            <aui:option value="right" label ="Right" />
        </aui:select>

    </aui:fieldset>

    <aui:button-row>
        <aui:button type="submit"/>
    </aui:button-row>
</aui:form>

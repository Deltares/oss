<%@ page import="java.util.Map" %>
<%@ page import="java.util.Collections" %>
<%@ include file="/META-INF/resources/init.jsp" %>

<%
    Map<String, String> selectionMap = (Map<String, String>) renderRequest.getAttribute("picklistFieldOptions");
    if (selectionMap == null){
        selectionMap = Collections.emptyMap();
    }
    String name = (String) renderRequest.getAttribute("name");
    if (name == null){
        name = "Filter";
    }
    String selection = (String) renderRequest.getAttribute("selection");

%>

<liferay-portlet:actionURL
        var="submitURL"
        name="submitForm"
/>
<aui:form method="post" name="selectionFacetForm" action="<%=submitURL%>" cssClass="selection-facet-form-dark">

    <aui:select
            name='<%="selection-facet-" + (name)%>'
            type="select"
            cssClass='select-dark'
            label=""  value="<%= selection  %>">
        <aui:option value="" label ='<%="Filter " + (name) + "..."%>' />
        <% for (String selectionValue : selectionMap.keySet()) { %>
        <aui:option value="<%=selectionValue%>" label ="<%=selectionMap.get(selectionValue)%>" />
        <%}%>
    </aui:select>
</aui:form>


<aui:script use="deltares-search-facet-util">

    let selectionFacet = document.getElementById("<portlet:namespace />selection-facet-<%=name%>");
    selectionFacet.addEventListener('change', function() {

    var form = document.querySelector('form[name="<portlet:namespace />selectionFacetForm"]')
    form.submit();
    });
</aui:script>
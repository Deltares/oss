<%@ page import="java.util.Map" %>
<%@ page import="java.util.Collections" %>
<%@ include file="/META-INF/resources/init.jsp" %>

<%
    Map<String, String> selectionMap = (Map<String, String>) request.getAttribute("picklistFieldOptions");
    if (selectionMap == null){
        selectionMap = Collections.emptyMap();
    }
    String selection = (String) request.getAttribute("selection");
    if (selection == null){
        selection = "";
    }
    String title = (String) request.getAttribute("title");
    if (title == null){
        title = "";
    }
    String cssClass = "selection-facet-form";
    String darkModus = (String) request.getAttribute("darkModus");
    if (Boolean.parseBoolean(darkModus)){
        cssClass = "selection-facet-form-dark";
    }
    String id = (String) request.getAttribute("id");
%>
<% if (selectionMap.isEmpty()) {%>

<div class="alert alert-info text-center">
    <liferay-ui:message key="facet.terms.caption"/>
</div>

<% } else { %>
<liferay-portlet:actionURL
        var="submitURL"
        name="submitForm"
/>
<aui:form method="post" name="selectionFacetForm" action="<%=submitURL%>" cssClass="<%= cssClass %>">

    <aui:select
            name='<%= "terms-selection-facet-" + ( id )%>'
            type="select"
            label="<%=(title)%>" >
        <aui:option value="" label ="facet.selection-facet.label.select" selected="<%=selection.isEmpty()%>"/>
        <% for (String selectionValue : selectionMap.keySet()) { %>
        <aui:option value="<%=selectionValue%>" label ="<%=selectionMap.get(selectionValue)%>" selected="<%=selectionValue.equals(selection)%>"/>
        <%}%>
    </aui:select>
</aui:form>


<aui:script use="deltares-search-facet-util">

    let selectionFacet = document.getElementById("<portlet:namespace />terms-selection-facet-<%=id%>");
    selectionFacet.value = "<%=selection%>";
    selectionFacet.addEventListener('change', function() {
        var form = document.querySelector('form[name="<portlet:namespace />selectionFacetForm"]')
        form.submit();
    });

</aui:script>
<% } %>
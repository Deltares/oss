<%@ include file="/META-INF/resources/init.jsp" %>
<%
    String selection = (String)request.getAttribute("dateToggleFacetSelection") ;
    if (selection == null || selection.isEmpty()){
        selection = "upcoming";
    }
    String cssClass = "selection-facet-form";
    String darkModus = (String) request.getAttribute("darkModus");
    if (Boolean.parseBoolean(darkModus)){
        cssClass = "selection-facet-form-dark";
    }
    String title = (String) request.getAttribute("title");
    if (title == null){
        title = "";
    }
%>

<liferay-portlet:actionURL
        var="submitURL"
        name="submitForm"
/>
<aui:form method="post" name="dateToggleFacetForm" action="<%=submitURL%>" cssClass="<%= cssClass %>">

    <aui:select
            name="dateToggleFacetSelection"
            type="select"
            label="<%=(title)%>" >
        <aui:option value="upcoming" label ="facet.selection-facet.label.upcoming" selected='<%= selection.equals("upcoming")%>' />
        <aui:option value="past" label ="facet.selection-facet.label.past" selected='<%=selection.equals("past")%>'/>
    </aui:select>
</aui:form>


<aui:script use="deltares-search-facet-util">

    let selectionFacet = document.getElementById("<portlet:namespace />dateToggleFacetSelection");
    selectionFacet.value = "<%=selection%>";
    selectionFacet.addEventListener('change', function() {
    var form = document.querySelector('form[name="<portlet:namespace />dateToggleFacetForm"]')
    form.submit();
    });
</aui:script>
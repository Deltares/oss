<%@ page import="java.util.Map" %>
<%@ include file="/META-INF/resources/init.jsp" %>

<%
	String name = (String) request.getAttribute("name");
	String title = (String) request.getAttribute("title");
	String selection = (String) request.getAttribute("selection");
	Map<String, String> selectionMap = (Map) request.getAttribute("selectionMap");
%>

<liferay-portlet:actionURL
		var="submitURL"
		name="submitForm"
/>
<aui:form method="post" name="selectionFacetForm" action="<%=submitURL%>" cssClass="selection-facet-form">

	<aui:select
			name='<%="selection-facet-" + (name)%>'
			type="select"
			cssClass='select'
			label="<%=title%>" >
		<aui:option value="" label ="facet.selection-facet.label.select" selected="<%=selection == null || selection.isEmpty() %>"/>
		<% for (String selectionValue : selectionMap.keySet()) { %>
			<aui:option value="<%=selectionValue%>" label ="<%=selectionMap.get(selectionValue)%>" selected="<%=selectionValue.equals(selection)%>"/>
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
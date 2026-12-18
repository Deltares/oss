<%@ page import="nl.deltares.search.util.FacetUtils" %>
<%@ page import="java.util.Map" %>
<%@ include file="/META-INF/resources/init.jsp" %>

<%
	String name = (String) request.getAttribute("name");
	String term = (String) request.getAttribute("term");
	String title = (String) request.getAttribute("title");
	String visibleAttribute = (String) request.getAttribute("visible");
	boolean visible = Boolean.parseBoolean(visibleAttribute);
	String selection = (String)request.getAttribute("selection");
	final Map<String, String> yesNoFieldOptions = FacetUtils.getYesNoFieldOptions();

	if (selection == null) {
		selection = "";
	}
	if (visible) {
%>

<liferay-portlet:actionURL
		var="submitURL"
		name="submitForm"
/>
<aui:form method="post" name="checkboxFacetForm" action="<%=submitURL%>">

	<aui:select
			name='<%="checkbox-facet-" + (name)%>'
			type="select"
			cssClass='select'
			label='<%=(title)%>' >
		<aui:option value="" label ="facet.selection-facet.label.select" />
		<% for (String selectionValue : yesNoFieldOptions.keySet()) { %>
		<aui:option value='<%=selectionValue%>'  label ='<%=(yesNoFieldOptions.get(selectionValue))%>' />
		<%}%>
	</aui:select>
</aui:form>


<aui:script use="deltares-search-facet-util">

	let facet = document.getElementById("<portlet:namespace />checkbox-facet-<%=name%>");
	if (facet) {
		facet.addEventListener('change', function() {
			var form = document.querySelector('form[name="<portlet:namespace />checkboxFacetForm"]')
			form.submit();
		});
		Array.from(facet.options).forEach(function(item){
			item.selected = item.value === '<%=selection%>';
        });
    }
</aui:script>
<% } else { %>

	<div class="alert alert-info text-center">
		<liferay-ui:message key="facet.switch.caption" arguments="<%= new String[]{term, selection} %>"/>
	</div>
<% } %>
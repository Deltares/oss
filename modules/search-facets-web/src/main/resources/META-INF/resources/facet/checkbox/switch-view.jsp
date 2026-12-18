<%@ include file="/META-INF/resources/init.jsp" %>

<%
	String name = (String) request.getAttribute("name");
	String term = (String) request.getAttribute("term");
	String title = (String) request.getAttribute("title");
	String inlineTitle = (String) request.getAttribute("inlineTitle");
	String visibleAttribute = (String) request.getAttribute("visible");
	boolean visible = Boolean.parseBoolean(visibleAttribute);
	String selection = (String)request.getAttribute("selection");

	if (selection == null) {
		selection = "";
	}
	if (visible){
%>

<liferay-portlet:actionURL
		var="submitURL"
		name="submitForm"
/>
<aui:form method="post" name="switchFacetForm" action="<%=submitURL%>">

	<aui:input
			name="<%=name%>"
			type="toggle-switch"
			cssClass="" value="<%=selection%>"
			label="<%= title %>" inlineLabel="<%=inlineTitle%>"/>
</aui:form>

<% } else { %>

<div class="alert alert-info text-center">
	<liferay-ui:message key="facet.switch.caption" arguments="<%= new String[]{term, selection} %>"/>
</div>
<%}%>

<% if(visible) { %>
<aui:script use="deltares-search-facet-util">

	let facet = document.getElementById("<portlet:namespace /><%=name%>");
	if (facet) {
	    facet.checked = <%=Boolean.parseBoolean(selection)%>;
		facet.addEventListener('change', function() {
			var form = document.querySelector('form[name="<portlet:namespace />switchFacetForm"]')
			form.submit();
		});
    }
</aui:script>
<%}%>
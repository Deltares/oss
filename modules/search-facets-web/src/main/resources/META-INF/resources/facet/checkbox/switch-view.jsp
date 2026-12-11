<%@ include file="/META-INF/resources/init.jsp" %>

<%
	String name = (String) renderRequest.getAttribute("name");
	String title = (String) renderRequest.getAttribute("title");
	String inlineTitle = (String) renderRequest.getAttribute("inlineTitle");

	String selection = (String)renderRequest.getAttribute("selection");

	if (selection == null) {
		selection = "";
	}
%>

<liferay-portlet:actionURL
		var="submitURL"
		name="submitForm"
/>
<aui:form method="post" name="switchFacetForm" action="<%=submitURL%>">

	<aui:input
			name='<%=name%>'
			type="toggle-switch"
			cssClass=""
			label="<%=title %>" inlineLabel="<%=inlineTitle%>" value="<%=selection%>" />
</aui:form>


<aui:script use="deltares-search-facet-util">

	let facet = document.getElementById("<portlet:namespace /><%=name%>");
	if (facet) {
		facet.addEventListener('change', function() {
			var form = document.querySelector('form[name="<portlet:namespace />switchFacetForm"]')
			form.submit();
		});
    }
</aui:script>
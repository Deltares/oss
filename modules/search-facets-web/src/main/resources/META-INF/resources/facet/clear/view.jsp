<%@ include file="/META-INF/resources/init.jsp" %>

<%
	String caption = (String) renderRequest.getAttribute("caption");
	if (caption == null || caption.isEmpty()){
		caption = "clearfacetform.clear";
	}
%>

<liferay-portlet:actionURL
		var="submitURL"
		name="submitForm"
/>
<aui:form method="post" name="clearFacetForm" action="<%=submitURL%>" cssClass="clear-facet-form">

	<aui:button type="submit" name="clearFacetSelection" value='<%=(caption)%>'/>

</aui:form>

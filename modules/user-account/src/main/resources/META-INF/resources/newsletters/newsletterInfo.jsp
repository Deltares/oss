<%@ taglib prefix="aui" uri="http://alloy.liferay.com/tld/alloy_util" %>
<%@ page import="com.liferay.portal.kernel.util.WebKeys" %>
<%@ page import="com.liferay.portal.kernel.dao.search.ResultRow" %>
<%@ page import="nl.deltares.portal.model.newsletters.NewsletterSelection" %>
<%
    ResultRow row = (ResultRow)request.getAttribute(WebKeys.SEARCH_CONTAINER_RESULT_ROW);
    NewsletterSelection newsletterSelection = (NewsletterSelection) row.getObject();
%>
<div>
    <h1><%=newsletterSelection.getName()%></h1>
    <%
        if(newsletterSelection.isConsentGroup()){
    %>
    <p><%=newsletterSelection.getDescription()%></p>
    <%
        }
    %>
</div>
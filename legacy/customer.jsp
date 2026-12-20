<%-- BEFORE: synthetic legacy JSP with scriptlets. No employer code. --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<html>
<head><title>Customer Quote</title></head>
<body>
<h1>Customer Quote</h1>
<%-- Unescaped output: XSS risk if customerName contains markup --%>
<p>Customer: <%= request.getAttribute("customerName") %></p>
<p>Total (incl. tax): $<%= request.getAttribute("total") %></p>
<% if (request.getAttribute("total") == null) { %>
<p>No quote available.</p>
<% } %>
</body>
</html>

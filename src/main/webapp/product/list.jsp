<%@ page language="java" contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>Title</title>
</head>
<body>
<div id="content">
  <h1>
    Content
  </h1>
  <c:forEach var="p" items="${listProducts}">
    <div class="product">
      <p><c:out value="${p.getName()}"/></p>
      <p><c:out value="${p.getPrice()}"/></p>
      <img width="170px" height="200px" src="<c:url value="/resources/uploads/${p.getImage()}"/>" />
    </div>
  </c:forEach>
</div>
</body>
</html>
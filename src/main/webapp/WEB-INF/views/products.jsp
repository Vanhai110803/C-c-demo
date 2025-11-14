<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<html>
<head>
    <title>Quản lý bán hàng</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 20px; }
        .error { color: red; }
        .success { color: green; }
        table { border-collapse: collapse; width: 100%; margin-top: 15px; }
        th, td { border: 1px solid #ccc; padding: 6px 8px; }
        th { background-color: #eee; }
        form.inline { display: inline; }
    </style>
</head>
<body>
<h2>Quản lý bán hàng (Products)</h2>

<c:if test="${not empty error}">
    <div class="error">${error}</div>
</c:if>
<c:if test="${not empty success}">
    <div class="success">${success}</div>
</c:if>

<h3>Thêm sản phẩm</h3>
<form action="${pageContext.request.contextPath}/products/add" method="post">
    ID: <input type="number" name="id" required />
    Tên: <input type="text" name="name" required />
    Giá: <input type="number" step="0.01" name="price" required />
    Số lượng: <input type="number" name="quantity" required />
    <button type="submit">Thêm</button>
</form>

<h3>Danh sách sản phẩm (trong bộ nhớ)</h3>
<table>
    <tr>
        <th>ID</th>
        <th>Tên</th>
        <th>Giá</th>
        <th>Số lượng</th>
    </tr>
    <c:forEach var="p" items="${products}">
        <tr>
            <td>${p.id}</td>
            <td>${p.name}</td>
   <td><fmt:formatNumber value="${p.price}" type="number" maxFractionDigits="2"/></td>
            <td>${p.quantity}</td>
        </tr>
    </c:forEach>
</table>

<br/><br/>
<a href="${pageContext.request.contextPath}/products/reset">Reset session</a>
</body>
</html>

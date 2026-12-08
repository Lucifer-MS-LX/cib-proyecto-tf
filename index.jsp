<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %><%
    jakarta.servlet.http.HttpSession ses = request.getSession(false);
    if (ses != null && ses.getAttribute("usuario") != null) {
        response.sendRedirect(request.getContextPath() + "/DashboardServlet");
    } else {
        response.sendRedirect(request.getContextPath() + "/LoginServlet");
    }
%>

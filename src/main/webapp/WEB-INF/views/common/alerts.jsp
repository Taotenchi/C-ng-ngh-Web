<%-- FILE: src/main/webapp/WEB-INF/views/common/alerts.jsp --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="hasAlert"
       value="${not empty sessionScope.flashSuccess or not empty sessionScope.flashError or not empty sessionScope.flashWarning or not empty requestScope.error or not empty requestScope.errors}"/>

<c:if test="${hasAlert}">
    <div class="container mt-3">
        <c:if test="${not empty sessionScope.flashSuccess}">
            <div class="alert alert-success alert-dismissible fade show" role="alert">
                <c:out value="${sessionScope.flashSuccess}"/>
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
            <c:remove var="flashSuccess" scope="session"/>
        </c:if>

        <c:if test="${not empty sessionScope.flashError}">
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                <c:out value="${sessionScope.flashError}"/>
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
            <c:remove var="flashError" scope="session"/>
        </c:if>

        <c:if test="${not empty sessionScope.flashWarning}">
            <div class="alert alert-warning alert-dismissible fade show" role="alert">
                <c:out value="${sessionScope.flashWarning}"/>
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
            <c:remove var="flashWarning" scope="session"/>
        </c:if>

        <c:if test="${not empty requestScope.error}">
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                <c:out value="${requestScope.error}"/>
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
        </c:if>

        <c:if test="${not empty requestScope.errors}">
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                <div class="fw-semibold mb-1">Vui lòng kiểm tra lại thông tin:</div>
                <ul class="mb-0 ps-3">
                    <c:forEach var="err" items="${requestScope.errors}">
                        <li><c:out value="${err}"/></li>
                    </c:forEach>
                </ul>
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
        </c:if>
    </div>
</c:if>

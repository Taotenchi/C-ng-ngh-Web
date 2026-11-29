<%-- FILE: src/main/webapp/WEB-INF/views/user/favorites.jsp --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Tin đăng yêu thích" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="container py-3">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <div>
            <h2 class="section-title">Danh sách tin yêu thích</h2>
            <p class="text-muted small mb-0">Các bất động sản đã lưu để tiện theo dõi và so sánh</p>
        </div>
        <a href="${pageContext.request.contextPath}/properties" class="btn btn-outline-primary btn-sm">
            Khám phá thêm tin mới
        </a>
    </div>

    <c:set var="cardReturnUrl" value="/user/favorites" scope="request"/>
    <div class="row g-3">
        <c:forEach var="item" items="${favorites}">
            <div class="col-md-6 col-lg-4">
                <c:set var="cardProp" value="${item}" scope="request"/>
                <jsp:include page="/WEB-INF/views/common/property-card.jsp"/>
            </div>
        </c:forEach>
        <c:if test="${empty favorites}">
            <div class="col-12">
                <div class="paper-card p-5 text-center">
                    <h5 class="fw-bold mb-2">Bạn chưa lưu tin bất động sản nào</h5>
                    <p class="text-muted small mb-3">Nhấn biểu tượng trái tim trên các tin đăng để lưu vào đây.</p>
                    <a href="${pageContext.request.contextPath}/properties" class="btn btn-primary btn-sm">Tìm bất động sản</a>
                </div>
            </div>
        </c:if>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

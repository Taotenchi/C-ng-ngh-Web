<%-- FILE: src/main/webapp/WEB-INF/views/error/404.jsp --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="404 - Không tìm thấy trang" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<div class="container py-5 text-center">
    <div class="paper-card mx-auto p-4 p-md-5" style="max-width: 540px;">
        <div class="display-1 fw-bold text-terracotta" style="font-family: var(--nd-font-serif);">404</div>
        <h3 class="mt-2">Không tìm thấy nội dung</h3>
        <p class="text-muted small">
            Trang hoặc tin đăng bạn đang tìm kiếm không tồn tại, đã bị xóa hoặc đang chờ duyệt.
        </p>
        <div class="d-flex justify-content-center gap-2 mt-3">
            <a href="${pageContext.request.contextPath}/home" class="btn btn-primary">
                Về trang chủ
            </a>
            <a href="${pageContext.request.contextPath}/properties" class="btn btn-outline-paper">Tìm kiếm tin đăng</a>
        </div>
    </div>
</div>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

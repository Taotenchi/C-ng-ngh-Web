<%-- FILE: src/main/webapp/WEB-INF/views/error/500.jsp --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="500 - Lỗi hệ thống" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<div class="container py-5 text-center">
    <div class="paper-card mx-auto p-4 p-md-5" style="max-width: 540px;">
        <div class="display-1 fw-bold text-moss" style="font-family: var(--nd-font-serif);">500</div>
        <h3 class="mt-2">Đã xảy ra lỗi hệ thống</h3>
        <p class="text-muted small">
            Hệ thống gặp sự cố khi xử lý yêu cầu của bạn. Vui lòng thử lại sau hoặc quay về trang chủ.
        </p>
        <div class="d-flex justify-content-center gap-2 mt-3">
            <a href="${pageContext.request.contextPath}/home" class="btn btn-primary">
                Về trang chủ
            </a>
        </div>
    </div>
</div>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

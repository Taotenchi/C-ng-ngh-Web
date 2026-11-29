<%-- FILE: src/main/webapp/WEB-INF/views/public/login.jsp --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Đăng nhập" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="container py-4">
    <div class="row justify-content-center">
        <div class="col-lg-10 col-xl-9">
            <div class="auth-split-wrapper">
                <div class="row g-0">
                    <!-- Ảnh bên trái -->
                    <div class="col-md-6 d-none d-md-flex auth-split-photo auth-photo-login align-items-end p-4">
                        <div class="auth-photo-caption">
                            <div class="small text-uppercase fw-semibold mb-1 opacity-75">NhàĐấtVN</div>
                            <h4 class="fw-bold mb-2">Không gian sống minh bạch và đáng tin cậy</h4>
                            <p class="small mb-0 opacity-75">
                                Đăng nhập để đăng tin bất động sản, lưu danh sách quan tâm và liên hệ trực tiếp với chủ nhà.
                            </p>
                        </div>
                    </div>

                    <!-- Form bên phải -->
                    <div class="col-md-6 p-4 p-lg-5">
                        <div class="mb-4">
                            <h3 class="fw-bold mb-1">Đăng nhập</h3>
                            <p class="text-muted small mb-0">Sử dụng tài khoản thành viên NhàĐấtVN</p>
                        </div>

                        <form method="post" action="${pageContext.request.contextPath}/login" class="needs-validation" novalidate>
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <c:if test="${not empty redirect}">
                                <input type="hidden" name="redirect" value="<c:out value='${redirect}'/>">
                            </c:if>

                            <div class="mb-3">
                                <label for="username" class="form-label small">Tên đăng nhập</label>
                                <input type="text" id="username" name="username" class="form-control" required
                                       value="<c:out value='${usernameVal}'/>" placeholder="Nhập tên đăng nhập">
                            </div>

                            <div class="mb-4">
                                <label for="password" class="form-label small">Mật khẩu</label>
                                <input type="password" id="password" name="password" class="form-control" required
                                       placeholder="Nhập mật khẩu">
                            </div>

                            <button type="submit" class="btn btn-primary w-100 py-2">
                                Đăng nhập
                            </button>
                        </form>

                        <div class="mt-4 pt-3 border-top small text-muted">
                            Chưa có tài khoản?
                            <a href="${pageContext.request.contextPath}/register" class="fw-semibold text-decoration-none" style="color: var(--nd-terracotta);">
                                Đăng ký ngay
                            </a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

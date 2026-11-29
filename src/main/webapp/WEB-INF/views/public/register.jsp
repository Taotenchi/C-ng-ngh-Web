<%-- FILE: src/main/webapp/WEB-INF/views/public/register.jsp --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Đăng ký tài khoản" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="container py-4">
    <div class="row justify-content-center">
        <div class="col-lg-11 col-xl-10">
            <div class="auth-split-wrapper">
                <div class="row g-0">
                    <!-- Ảnh bên trái -->
                    <div class="col-md-5 d-none d-md-flex auth-split-photo auth-photo-register align-items-end p-4">
                        <div class="auth-photo-caption">
                            <div class="small text-uppercase fw-semibold mb-1 opacity-75">Thành viên mới</div>
                            <h4 class="fw-bold mb-2">Đăng tin mua bán và cho thuê dễ dàng</h4>
                            <p class="small mb-0 opacity-75">
                                Tạo tài khoản miễn phí để quản lý tin đăng, theo dõi lượt xem và kết nối với người mua tiềm năng.
                            </p>
                        </div>
                    </div>

                    <!-- Form bên phải -->
                    <div class="col-md-7 p-4 p-lg-5">
                        <div class="mb-4">
                            <h3 class="fw-bold mb-1">Đăng ký tài khoản</h3>
                            <p class="text-muted small mb-0">Điền đầy đủ thông tin bên dưới để tạo tài khoản</p>
                        </div>

                        <form method="post" action="${pageContext.request.contextPath}/register"
                              id="registerForm" class="needs-validation" novalidate>
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

                            <div class="row g-3">
                                <div class="col-md-6">
                                    <label for="regUsername" class="form-label small">Tên đăng nhập *</label>
                                    <input type="text" id="regUsername" name="username" class="form-control" required
                                           pattern="^[a-zA-Z0-9_]{4,30}$"
                                           value="<c:out value='${usernameVal}'/>" placeholder="vd: nguyenvana">
                                    <div class="form-text">4-30 ký tự chữ, số hoặc gạch dưới.</div>
                                </div>

                                <div class="col-md-6">
                                    <label for="regFullName" class="form-label small">Họ và tên *</label>
                                    <input type="text" id="regFullName" name="fullName" class="form-control" required
                                           minlength="2" maxlength="100"
                                           value="<c:out value='${fullNameVal}'/>" placeholder="Nguyễn Văn A">
                                </div>

                                <div class="col-md-6">
                                    <label for="regEmail" class="form-label small">Email *</label>
                                    <input type="email" id="regEmail" name="email" class="form-control" required
                                           value="<c:out value='${emailVal}'/>" placeholder="email@example.com">
                                </div>

                                <div class="col-md-6">
                                    <label for="regPhone" class="form-label small">Số điện thoại *</label>
                                    <input type="tel" id="regPhone" name="phone" class="form-control" required
                                           pattern="^(0|\+84)(3|5|7|8|9)[0-9]{8}$"
                                           value="<c:out value='${phoneVal}'/>" placeholder="0912345678">
                                </div>

                                <div class="col-md-6">
                                    <label for="regPassword" class="form-label small">Mật khẩu *</label>
                                    <input type="password" id="regPassword" name="password" class="form-control" required
                                           minlength="6" maxlength="100" placeholder="Tối thiểu 6 ký tự">
                                </div>

                                <div class="col-md-6">
                                    <label for="regConfirmPassword" class="form-label small">Nhập lại mật khẩu *</label>
                                    <input type="password" id="regConfirmPassword" name="confirmPassword" class="form-control" required
                                           minlength="6" maxlength="100" placeholder="Xác nhận mật khẩu">
                                </div>
                            </div>

                            <button type="submit" class="btn btn-primary w-100 py-2 mt-4">
                                Đăng ký tài khoản
                            </button>
                        </form>

                        <div class="mt-4 pt-3 border-top small text-muted">
                            Đã có tài khoản?
                            <a href="${pageContext.request.contextPath}/login" class="fw-semibold text-decoration-none" style="color: var(--nd-terracotta);">
                                Đăng nhập
                            </a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

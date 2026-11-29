<%-- FILE: src/main/webapp/WEB-INF/views/user/profile.jsp --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Hồ sơ cá nhân" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="container py-3">
    <h2 class="section-title mb-4">Tài khoản &amp; Bảo mật</h2>

    <div class="row g-4">
        <!-- Cập nhật hồ sơ -->
        <div class="col-lg-6">
            <div class="card h-100">
                <div class="card-header fw-bold py-3">Thông tin cá nhân</div>
                <div class="card-body p-4">
                    <form method="post" action="${pageContext.request.contextPath}/user/profile"
                          class="needs-validation" novalidate>
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

                        <div class="mb-3">
                            <label class="form-label small">Tên đăng nhập</label>
                            <input type="text" class="form-control" disabled
                                   value="<c:out value='${sessionScope.currentUser.username}'/>">
                        </div>

                        <div class="mb-3">
                            <label for="profileFullName" class="form-label small">Họ và tên *</label>
                            <input type="text" id="profileFullName" name="fullName" class="form-control" required
                                   minlength="2" maxlength="100"
                                   value="<c:out value='${not empty fullNameVal ? fullNameVal : sessionScope.currentUser.fullName}'/>">
                        </div>

                        <div class="mb-3">
                            <label for="profileEmail" class="form-label small">Email *</label>
                            <input type="email" id="profileEmail" name="email" class="form-control" required
                                   value="<c:out value='${not empty emailVal ? emailVal : sessionScope.currentUser.email}'/>">
                        </div>

                        <div class="mb-3">
                            <label for="profilePhone" class="form-label small">Số điện thoại *</label>
                            <input type="tel" id="profilePhone" name="phone" class="form-control" required
                                   pattern="^(0|\+84)(3|5|7|8|9)[0-9]{8}$"
                                   value="<c:out value='${not empty phoneVal ? phoneVal : sessionScope.currentUser.phone}'/>">
                        </div>

                        <button type="submit" class="btn btn-primary">
                            Cập nhật hồ sơ
                        </button>
                    </form>
                </div>
            </div>
        </div>

        <!-- Đổi mật khẩu -->
        <div class="col-lg-6" id="passwordTab">
            <div class="card h-100">
                <div class="card-header fw-bold py-3">Đổi mật khẩu</div>
                <div class="card-body p-4">
                    <form method="post" action="${pageContext.request.contextPath}/user/change-password"
                          id="changePasswordForm" class="needs-validation" novalidate>
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

                        <div class="mb-3">
                            <label for="currentPassword" class="form-label small">Mật khẩu hiện tại *</label>
                            <input type="password" id="currentPassword" name="currentPassword" class="form-control" required>
                        </div>

                        <div class="mb-3">
                            <label for="newPassword" class="form-label small">Mật khẩu mới *</label>
                            <input type="password" id="newPassword" name="newPassword" class="form-control" required
                                   minlength="6" maxlength="100">
                            <div class="form-text">Tối thiểu 6 ký tự.</div>
                        </div>

                        <div class="mb-3">
                            <label for="confirmPassword" class="form-label small">Nhập lại mật khẩu mới *</label>
                            <input type="password" id="confirmPassword" name="confirmPassword" class="form-control" required
                                   minlength="6" maxlength="100">
                        </div>

                        <button type="submit" class="btn btn-terracotta">
                            Đổi mật khẩu
                        </button>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

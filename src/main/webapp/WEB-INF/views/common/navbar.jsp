<%-- FILE: src/main/webapp/WEB-INF/views/common/navbar.jsp --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<nav class="navbar navbar-expand-lg navbar-dark nd-navbar sticky-top">
    <div class="container">
        <a class="navbar-brand" href="${pageContext.request.contextPath}/home">NhàĐấtVN</a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#mainNavbar"
                aria-controls="mainNavbar" aria-expanded="false" aria-label="Mở menu">
            <span class="navbar-toggler-icon"></span>
        </button>

        <div class="collapse navbar-collapse" id="mainNavbar">
            <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                <li class="nav-item">
                    <a class="nav-link" href="${pageContext.request.contextPath}/home">Trang chủ</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link" href="${pageContext.request.contextPath}/properties?type=SALE">Nhà đất bán</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link" href="${pageContext.request.contextPath}/properties?type=RENT">Cho thuê</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link" href="${pageContext.request.contextPath}/properties">Tìm kiếm</a>
                </li>
                <c:if test="${not empty sessionScope.currentUser and sessionScope.currentUser.admin}">
                    <li class="nav-item dropdown">
                        <a class="nav-link dropdown-toggle fw-semibold" href="#" role="button"
                           data-bs-toggle="dropdown" aria-expanded="false">
                            Quản trị
                        </a>
                        <ul class="dropdown-menu">
                            <li>
                                <a class="dropdown-item" href="${pageContext.request.contextPath}/admin/dashboard">
                                    Dashboard thống kê
                                </a>
                            </li>
                            <li>
                                <a class="dropdown-item" href="${pageContext.request.contextPath}/admin/properties?status=PENDING">
                                    Duyệt &amp; quản lý tin
                                </a>
                            </li>
                            <li>
                                <a class="dropdown-item" href="${pageContext.request.contextPath}/admin/users">
                                    Quản lý người dùng
                                </a>
                            </li>
                            <li><hr class="dropdown-divider"></li>
                            <li>
                                <a class="dropdown-item" href="${pageContext.request.contextPath}/admin/categories">
                                    Quản lý danh mục
                                </a>
                            </li>
                            <li>
                                <a class="dropdown-item" href="${pageContext.request.contextPath}/admin/locations">
                                    Quản lý khu vực
                                </a>
                            </li>
                        </ul>
                    </li>
                </c:if>
            </ul>

            <div class="d-flex align-items-center gap-2 flex-wrap">
                <c:choose>
                    <c:when test="${not empty sessionScope.currentUser}">
                        <a class="btn btn-terracotta btn-sm"
                           href="${pageContext.request.contextPath}/user/property/new">
                            Đăng tin
                        </a>
                        <div class="dropdown">
                            <button class="btn btn-outline-light btn-sm dropdown-toggle" type="button"
                                    data-bs-toggle="dropdown" aria-expanded="false">
                                <c:out value="${sessionScope.currentUser.fullName}"/>
                            </button>
                            <ul class="dropdown-menu dropdown-menu-end">
                                <li class="dropdown-header small text-muted">
                                    @<c:out value="${sessionScope.currentUser.username}"/>
                                    (<c:out value="${sessionScope.currentUser.role}"/>)
                                </li>
                                <li><hr class="dropdown-divider"></li>
                                <li>
                                    <a class="dropdown-item" href="${pageContext.request.contextPath}/user/my-properties">
                                        Tin của tôi
                                    </a>
                                </li>
                                <li>
                                    <a class="dropdown-item" href="${pageContext.request.contextPath}/user/favorites">
                                        Tin yêu thích
                                    </a>
                                </li>
                                <li>
                                    <a class="dropdown-item" href="${pageContext.request.contextPath}/user/profile">
                                        Hồ sơ &amp; Đổi mật khẩu
                                    </a>
                                </li>
                                <li><hr class="dropdown-divider"></li>
                                <li>
                                    <a class="dropdown-item text-danger" href="${pageContext.request.contextPath}/logout">
                                        Đăng xuất
                                    </a>
                                </li>
                            </ul>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <a class="btn btn-outline-light btn-sm" href="${pageContext.request.contextPath}/login">
                            Đăng nhập
                        </a>
                        <a class="btn btn-terracotta btn-sm" href="${pageContext.request.contextPath}/register">
                            Đăng ký
                        </a>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</nav>

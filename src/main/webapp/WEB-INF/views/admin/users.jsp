<%-- FILE: src/main/webapp/WEB-INF/views/admin/users.jsp --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Quản lý người dùng" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="container-fluid py-3 px-4">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <h2 class="section-title mb-0">Quản lý người dùng</h2>
        <span class="badge nd-badge-moss px-3 py-2">${users.size()} tài khoản</span>
    </div>

    <div class="card">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0 small">
                <thead class="table-light">
                    <tr>
                        <th>Tài khoản</th>
                        <th>Email / SĐT</th>
                        <th>Vai trò</th>
                        <th>Trạng thái</th>
                        <th>Ngày tạo</th>
                        <th class="text-end">Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="u" items="${users}">
                        <c:set var="isSelf" value="${u.id eq sessionScope.currentUser.id}"/>
                        <tr>
                            <td>
                                <div class="fw-semibold">
                                    <c:out value="${u.fullName}"/>
                                    <c:if test="${isSelf}">
                                        <span class="badge nd-badge-moss ms-1">Bạn</span>
                                    </c:if>
                                </div>
                                <div class="text-muted">@<c:out value="${u.username}"/></div>
                            </td>
                            <td>
                                <div><c:out value="${u.email}"/></div>
                                <div class="text-muted"><c:out value="${u.phone}"/></div>
                            </td>
                            <td>
                                <span class="badge ${u.role eq 'ADMIN' ? 'nd-badge-terracotta' : 'nd-badge-neutral'}">
                                    <c:out value="${u.role}"/>
                                </span>
                            </td>
                            <td>
                                <span class="badge ${u.status eq 'ACTIVE' ? 'nd-badge-soft' : 'nd-badge-terracotta-soft'}">
                                    <c:out value="${u.status eq 'ACTIVE' ? 'Hoạt động' : 'Bị khóa'}"/>
                                </span>
                            </td>
                            <td class="text-muted"><c:out value="${u.createdAtFormatted}"/></td>
                            <td class="text-end text-nowrap">
                                <c:if test="${not isSelf}">
                                    <form method="post" action="${pageContext.request.contextPath}/admin/user/toggle-lock" class="d-inline"
                                          onsubmit="return confirm('${u.status eq 'ACTIVE' ? 'Khóa' : 'Mở khóa'} tài khoản @${u.username}?');">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="userId" value="${u.id}">
                                        <button type="submit" class="btn btn-sm ${u.status eq 'ACTIVE' ? 'btn-terracotta' : 'btn-primary'}">
                                            ${u.status eq 'ACTIVE' ? 'Khóa' : 'Mở khóa'}
                                        </button>
                                    </form>
                                    <form method="post" action="${pageContext.request.contextPath}/admin/user/role" class="d-inline"
                                          onsubmit="return confirm('Đổi vai trò tài khoản @${u.username} thành ${u.role eq 'ADMIN' ? 'USER' : 'ADMIN'}?');">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="userId" value="${u.id}">
                                        <input type="hidden" name="role" value="${u.role eq 'ADMIN' ? 'USER' : 'ADMIN'}">
                                        <button type="submit" class="btn btn-sm btn-outline-primary">
                                            ${u.role eq 'ADMIN' ? 'Chuyển USER' : 'Chuyển ADMIN'}
                                        </button>
                                    </form>
                                </c:if>
                                <c:if test="${isSelf}">
                                    <span class="text-muted small">Tài khoản hiện tại</span>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

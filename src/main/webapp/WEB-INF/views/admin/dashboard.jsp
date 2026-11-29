<%-- FILE: src/main/webapp/WEB-INF/views/admin/dashboard.jsp --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Dashboard quản trị" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="container-fluid py-3 px-4">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h2 class="section-title">Dashboard thống kê</h2>
            <p class="text-muted small mb-0">Tổng quan hoạt động toàn hệ thống</p>
        </div>
        <div class="d-flex gap-2">
            <a href="${pageContext.request.contextPath}/admin/properties?status=PENDING" class="btn btn-terracotta btn-sm">
                Duyệt tin (${stats.pendingProperties})
            </a>
        </div>
    </div>

    <!-- Thẻ thống kê chính -->
    <div class="row g-3 mb-4">
        <div class="col-6 col-md-3">
            <div class="card h-100">
                <div class="card-body">
                    <div class="h3 fw-bold text-moss mb-1">${stats.totalProperties}</div>
                    <div class="small text-muted">Tổng tin đăng</div>
                </div>
            </div>
        </div>
        <div class="col-6 col-md-3">
            <div class="card h-100">
                <div class="card-body">
                    <div class="h3 fw-bold text-moss mb-1">${stats.approvedProperties}</div>
                    <div class="small text-muted">Đã duyệt</div>
                </div>
            </div>
        </div>
        <div class="col-6 col-md-3">
            <div class="card h-100">
                <div class="card-body">
                    <div class="h3 fw-bold text-terracotta mb-1">${stats.pendingProperties}</div>
                    <div class="small text-muted">Chờ duyệt</div>
                </div>
            </div>
        </div>
        <div class="col-6 col-md-3">
            <div class="card h-100">
                <div class="card-body">
                    <div class="h3 fw-bold text-moss mb-1">${stats.totalUsers}</div>
                    <div class="small text-muted">Người dùng</div>
                </div>
            </div>
        </div>
    </div>

    <!-- Hàng thống kê phụ -->
    <div class="row g-3 mb-4">
        <div class="col-6 col-md-2">
            <div class="paper-panel text-center p-3">
                <div class="h4 fw-bold text-terracotta mb-0">${stats.saleProperties}</div>
                <div class="small text-muted">Tin bán</div>
            </div>
        </div>
        <div class="col-6 col-md-2">
            <div class="paper-panel text-center p-3">
                <div class="h4 fw-bold text-moss mb-0">${stats.rentProperties}</div>
                <div class="small text-muted">Tin cho thuê</div>
            </div>
        </div>
        <div class="col-6 col-md-2">
            <div class="paper-panel text-center p-3">
                <div class="h4 fw-bold text-muted mb-0">${stats.hiddenProperties}</div>
                <div class="small text-muted">Tin đã ẩn</div>
            </div>
        </div>
        <div class="col-6 col-md-2">
            <div class="paper-panel text-center p-3">
                <div class="h4 fw-bold text-moss mb-0">${stats.activeUsers}</div>
                <div class="small text-muted">User hoạt động</div>
            </div>
        </div>
        <div class="col-6 col-md-2">
            <div class="paper-panel text-center p-3">
                <div class="h4 fw-bold text-terracotta mb-0">${stats.lockedUsers}</div>
                <div class="small text-muted">User bị khóa</div>
            </div>
        </div>
        <div class="col-6 col-md-2">
            <div class="paper-panel text-center p-3">
                <div class="h4 fw-bold text-moss mb-0">${stats.totalViews}</div>
                <div class="small text-muted">Tổng lượt xem</div>
            </div>
        </div>
    </div>

    <div class="row g-4">
        <!-- Tin chờ duyệt -->
        <div class="col-lg-8">
            <div class="card">
                <div class="card-header py-3 d-flex justify-content-between align-items-center">
                    <span class="fw-bold">Tin đăng mới chờ duyệt</span>
                    <a href="${pageContext.request.contextPath}/admin/properties?status=PENDING" class="btn btn-outline-terracotta btn-sm">Xem tất cả</a>
                </div>
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0 small">
                        <thead class="table-light">
                            <tr>
                                <th>Tin đăng</th>
                                <th>Người đăng</th>
                                <th>Giá / DT</th>
                                <th>Ngày đăng</th>
                                <th>Thao tác nhanh</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="p" items="${recentPending}">
                                <tr>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/property?id=${p.id}"
                                           class="fw-semibold text-decoration-none d-block" style="max-width:220px; white-space:nowrap; overflow:hidden; text-overflow:ellipsis;">
                                            <c:out value="${p.title}"/>
                                        </a>
                                        <span class="text-muted"><c:out value="${p.categoryName}"/></span>
                                    </td>
                                    <td><c:out value="${p.ownerName}"/></td>
                                    <td>
                                        <div class="text-terracotta fw-semibold"><c:out value="${p.formattedPrice}"/></div>
                                        <div class="text-muted"><c:out value="${p.formattedArea}"/></div>
                                    </td>
                                    <td class="text-muted"><c:out value="${p.createdDateFormatted}"/></td>
                                    <td class="text-nowrap">
                                        <form method="post" action="${pageContext.request.contextPath}/admin/property/status" class="d-inline">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${p.id}">
                                            <input type="hidden" name="status" value="APPROVED">
                                            <input type="hidden" name="returnUrl" value="/admin/dashboard">
                                            <button type="submit" class="btn btn-sm btn-primary py-0">
                                                Duyệt
                                            </button>
                                        </form>
                                        <form method="post" action="${pageContext.request.contextPath}/admin/property/status" class="d-inline">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${p.id}">
                                            <input type="hidden" name="status" value="HIDDEN">
                                            <input type="hidden" name="returnUrl" value="/admin/dashboard">
                                            <button type="submit" class="btn btn-sm btn-outline-paper py-0">
                                                Ẩn
                                            </button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty recentPending}">
                                <tr><td colspan="5" class="text-center py-3 text-muted">Không có tin nào đang chờ duyệt.</td></tr>
                            </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>

        <!-- Thống kê danh mục & liên hệ gần đây -->
        <div class="col-lg-4">
            <div class="card mb-4">
                <div class="card-header py-3 fw-bold">
                    Tin theo danh mục
                </div>
                <ul class="list-group list-group-flush">
                    <c:forEach var="cat" items="${categoryStats}">
                        <li class="list-group-item d-flex justify-content-between small px-3 py-2">
                            <span><c:out value="${cat.name}"/></span>
                            <span class="badge nd-badge-moss">${cat.propertyCount}</span>
                        </li>
                    </c:forEach>
                </ul>
                <div class="card-footer bg-white text-center small">
                    <a href="${pageContext.request.contextPath}/admin/categories">Quản lý danh mục</a>
                </div>
            </div>

            <div class="card">
                <div class="card-header py-3 fw-bold">
                    Liên hệ gần đây (${stats.totalContacts} tổng)
                </div>
                <ul class="list-group list-group-flush">
                    <c:forEach var="ct" items="${recentContacts}">
                        <li class="list-group-item small px-3 py-2">
                            <div class="fw-semibold"><c:out value="${ct.senderName}"/></div>
                            <div class="text-muted text-truncate" style="max-width: 220px;"><c:out value="${ct.message}"/></div>
                            <div class="text-muted" style="font-size: 0.75rem;"><c:out value="${ct.createdAtFormatted}"/></div>
                        </li>
                    </c:forEach>
                    <c:if test="${empty recentContacts}">
                        <li class="list-group-item small text-center text-muted py-3">Chưa có liên hệ nào.</li>
                    </c:if>
                </ul>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

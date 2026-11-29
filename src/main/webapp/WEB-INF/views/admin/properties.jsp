<%-- FILE: src/main/webapp/WEB-INF/views/admin/properties.jsp --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Quản lý tin đăng" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="container-fluid py-3 px-4">
    <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
        <h2 class="section-title mb-0">Quản lý tin đăng</h2>
        <div class="d-flex gap-2 flex-wrap">
            <span class="badge nd-badge-terracotta-soft p-2">Chờ duyệt: ${stats.pendingProperties}</span>
            <span class="badge nd-badge-soft p-2">Đã duyệt: ${stats.approvedProperties}</span>
            <span class="badge nd-badge-neutral p-2">Đã ẩn: ${stats.hiddenProperties}</span>
        </div>
    </div>

    <!-- Thanh lọc + tìm kiếm -->
    <form method="get" action="${pageContext.request.contextPath}/admin/properties"
          class="card p-3 mb-3">
        <div class="row g-2 align-items-end">
            <div class="col-md-4">
                <label class="form-label small mb-1">Từ khóa tiêu đề</label>
                <input type="text" name="keyword" class="form-control form-control-sm"
                       value="<c:out value='${filter.keyword}'/>" placeholder="Tìm theo tiêu đề...">
            </div>
            <div class="col-md-3">
                <label class="form-label small mb-1">Lọc theo trạng thái</label>
                <select name="status" class="form-select form-select-sm">
                    <option value="ALL" ${filter.status eq 'ALL' ? 'selected' : ''}>Tất cả trạng thái</option>
                    <option value="PENDING" ${filter.status eq 'PENDING' ? 'selected' : ''}>Chờ duyệt</option>
                    <option value="APPROVED" ${filter.status eq 'APPROVED' ? 'selected' : ''}>Đã duyệt</option>
                    <option value="HIDDEN" ${filter.status eq 'HIDDEN' ? 'selected' : ''}>Đã ẩn</option>
                </select>
            </div>
            <div class="col-md-2">
                <button type="submit" class="btn btn-primary btn-sm w-100">
                    Lọc
                </button>
            </div>
            <div class="col-md-2">
                <a href="${pageContext.request.contextPath}/admin/properties" class="btn btn-outline-paper btn-sm w-100">
                    Đặt lại
                </a>
            </div>
        </div>
    </form>

    <div class="card">
        <div class="card-header py-3 small text-muted">
            Hiển thị <strong>${properties.size()}</strong> / <strong>${totalProperties}</strong> tin
            (Trang ${filter.page}/${totalPages})
        </div>
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0 small">
                <thead class="table-light">
                    <tr>
                        <th>Tin đăng</th>
                        <th>Người đăng</th>
                        <th>Loại / Giá</th>
                        <th>Trạng thái</th>
                        <th>Lượt xem</th>
                        <th>Ngày đăng</th>
                        <th class="text-end">Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:set var="currentUrl" value="/admin/properties?status=${filter.status}&amp;keyword=${filter.keyword}&amp;page=${filter.page}"/>
                    <c:forEach var="p" items="${properties}">
                        <tr>
                            <td style="min-width:240px;">
                                <a href="${pageContext.request.contextPath}/property?id=${p.id}"
                                   class="fw-semibold text-decoration-none text-dark d-block"
                                   style="max-width:240px; white-space:nowrap; overflow:hidden; text-overflow:ellipsis;" target="_blank">
                                    <c:out value="${p.title}"/>
                                </a>
                                <span class="text-muted"><c:out value="${p.fullLocation}"/></span>
                            </td>
                            <td><c:out value="${p.ownerName}"/></td>
                            <td>
                                <span class="badge ${p.type eq 'SALE' ? 'nd-badge-terracotta-soft' : 'nd-badge-soft'}">
                                    <c:out value="${p.type eq 'SALE' ? 'Bán' : 'Thuê'}"/>
                                </span>
                                <div class="text-terracotta fw-semibold"><c:out value="${p.formattedPrice}"/></div>
                            </td>
                            <td><span class="badge ${p.statusBadgeClass}"><c:out value="${p.statusLabel}"/></span></td>
                            <td>${p.views}</td>
                            <td class="text-muted"><c:out value="${p.createdDateFormatted}"/></td>
                            <td class="text-end text-nowrap">
                                <c:if test="${p.status ne 'APPROVED'}">
                                    <form method="post" action="${pageContext.request.contextPath}/admin/property/status" class="d-inline">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="id" value="${p.id}">
                                        <input type="hidden" name="status" value="APPROVED">
                                        <input type="hidden" name="returnUrl" value="${currentUrl}">
                                        <button type="submit" class="btn btn-sm btn-primary" title="Duyệt tin">
                                            Duyệt
                                        </button>
                                    </form>
                                </c:if>
                                <c:if test="${p.status ne 'HIDDEN'}">
                                    <form method="post" action="${pageContext.request.contextPath}/admin/property/status" class="d-inline">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="id" value="${p.id}">
                                        <input type="hidden" name="status" value="HIDDEN">
                                        <input type="hidden" name="returnUrl" value="${currentUrl}">
                                        <button type="submit" class="btn btn-sm btn-outline-paper" title="Ẩn tin">
                                            Ẩn
                                        </button>
                                    </form>
                                </c:if>
                                <form method="post" action="${pageContext.request.contextPath}/admin/property/delete" class="d-inline"
                                      onsubmit="return confirm('Xóa vĩnh viễn tin đăng này?');">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="id" value="${p.id}">
                                    <input type="hidden" name="returnUrl" value="${currentUrl}">
                                    <button type="submit" class="btn btn-sm btn-outline-terracotta" title="Xóa tin">
                                        <i class="bi bi-trash"></i>
                                    </button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty properties}">
                        <tr><td colspan="7" class="text-center py-4 text-muted">Không tìm thấy tin đăng nào.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>

        <!-- Phân trang -->
        <c:if test="${totalPages > 1}">
            <div class="card-footer bg-white">
                <nav>
                    <ul class="pagination pagination-sm justify-content-center mb-0">
                        <li class="page-item ${filter.page <= 1 ? 'disabled' : ''}">
                            <a class="page-link"
                               href="${pageContext.request.contextPath}/admin/properties?status=${filter.status}&keyword=<c:out value='${filter.keyword}'/>&page=${filter.page - 1}">Trước</a>
                        </li>
                        <c:forEach var="i" begin="1" end="${totalPages}">
                            <li class="page-item ${i eq filter.page ? 'active' : ''}">
                                <a class="page-link"
                                   href="${pageContext.request.contextPath}/admin/properties?status=${filter.status}&keyword=<c:out value='${filter.keyword}'/>&page=${i}">${i}</a>
                            </li>
                        </c:forEach>
                        <li class="page-item ${filter.page >= totalPages ? 'disabled' : ''}">
                            <a class="page-link"
                               href="${pageContext.request.contextPath}/admin/properties?status=${filter.status}&keyword=<c:out value='${filter.keyword}'/>&page=${filter.page + 1}">Sau</a>
                        </li>
                    </ul>
                </nav>
            </div>
        </c:if>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

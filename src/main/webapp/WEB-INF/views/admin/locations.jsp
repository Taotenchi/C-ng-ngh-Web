<%-- FILE: src/main/webapp/WEB-INF/views/admin/locations.jsp --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Quản lý khu vực" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="container py-3">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <h2 class="section-title mb-0">Quản lý khu vực địa lý</h2>
    </div>

    <div class="row g-4">
        <!-- Form thêm / sửa -->
        <div class="col-lg-4">
            <div class="card">
                <div class="card-header fw-bold py-3" id="locFormTitle">Thêm khu vực mới</div>
                <div class="card-body p-4">
                    <form method="post" action="${pageContext.request.contextPath}/admin/locations"
                          id="locationForm" class="needs-validation" novalidate>
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                        <input type="hidden" name="action" value="create" id="locAction">
                        <input type="hidden" name="id" value="" id="locId">

                        <div class="mb-3">
                            <label for="locCity" class="form-label small">Tỉnh / Thành phố *</label>
                            <input type="text" id="locCity" name="city" class="form-control" required
                                   minlength="2" maxlength="100" placeholder="Ví dụ: Đà Nẵng">
                        </div>
                        <div class="mb-3">
                            <label for="locDistrict" class="form-label small">Quận / Huyện *</label>
                            <input type="text" id="locDistrict" name="district" class="form-control" required
                                   minlength="2" maxlength="100" placeholder="Ví dụ: Hải Châu">
                        </div>
                        <div class="mb-3">
                            <label for="locWard" class="form-label small">Phường / Xã</label>
                            <input type="text" id="locWard" name="ward" class="form-control"
                                   maxlength="100" placeholder="Tùy chọn">
                        </div>
                        <div class="d-flex gap-2">
                            <button type="submit" class="btn btn-primary flex-grow-1" id="locSubmitBtn">
                                Thêm khu vực
                            </button>
                            <button type="button" class="btn btn-outline-paper d-none" id="locCancelBtn">
                                Hủy
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <!-- Danh sách -->
        <div class="col-lg-8">
            <div class="card">
                <div class="card-header py-3 fw-bold">
                    Danh sách khu vực (${locations.size()})
                </div>
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0 small">
                        <thead class="table-light">
                            <tr>
                                <th>Tỉnh/TP</th>
                                <th>Quận/Huyện</th>
                                <th>Phường/Xã</th>
                                <th>Tin đăng</th>
                                <th class="text-end">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="loc" items="${locations}">
                                <tr>
                                    <td><c:out value="${loc.city}"/></td>
                                    <td><c:out value="${loc.district}"/></td>
                                    <td><c:out value="${not empty loc.ward ? loc.ward : '—'}"/></td>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/properties?locationId=${loc.id}"
                                           class="badge nd-badge-moss text-decoration-none" target="_blank">
                                            ${loc.propertyCount} tin
                                        </a>
                                    </td>
                                    <td class="text-end text-nowrap">
                                        <button type="button" class="btn btn-sm btn-outline-primary btn-edit-loc"
                                                data-loc-id="${loc.id}"
                                                data-loc-city="<c:out value='${loc.city}'/>"
                                                data-loc-district="<c:out value='${loc.district}'/>"
                                                data-loc-ward="<c:out value='${loc.ward}'/>">
                                            Sửa
                                        </button>
                                        <form method="post" action="${pageContext.request.contextPath}/admin/locations" class="d-inline"
                                              onsubmit="return confirm('Xóa khu vực \'${loc.fullName}\'?');">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="id" value="${loc.id}">
                                            <button type="submit" class="btn btn-sm btn-outline-terracotta" title="Xóa">
                                                <i class="bi bi-trash"></i>
                                            </button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty locations}">
                                <tr><td colspan="5" class="text-center py-3 text-muted">Chưa có khu vực nào.</td></tr>
                            </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

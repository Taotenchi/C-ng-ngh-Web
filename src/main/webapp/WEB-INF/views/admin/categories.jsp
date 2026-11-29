<%-- FILE: src/main/webapp/WEB-INF/views/admin/categories.jsp --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Quản lý danh mục" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="container py-3">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <h2 class="section-title mb-0">Quản lý danh mục bất động sản</h2>
    </div>

    <div class="row g-4">
        <!-- Form thêm mới -->
        <div class="col-lg-4">
            <div class="card">
                <div class="card-header fw-bold py-3">Thêm danh mục mới</div>
                <div class="card-body p-4">
                    <form method="post" action="${pageContext.request.contextPath}/admin/categories"
                          class="needs-validation" novalidate>
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                        <input type="hidden" name="action" value="create">
                        <div class="mb-3">
                            <label for="newCatName" class="form-label small">Tên danh mục *</label>
                            <input type="text" id="newCatName" name="name" class="form-control" required
                                   minlength="2" maxlength="100" placeholder="Ví dụ: Căn hộ Studio">
                        </div>
                        <button type="submit" class="btn btn-primary w-100">
                            Thêm danh mục
                        </button>
                    </form>
                </div>
            </div>
        </div>

        <!-- Danh sách -->
        <div class="col-lg-8">
            <div class="card">
                <div class="card-header py-3 d-flex justify-content-between">
                    <span class="fw-bold">Danh sách danh mục (${categories.size()})</span>
                </div>
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0 small">
                        <thead class="table-light">
                            <tr>
                                <th>Tên danh mục</th>
                                <th>Số tin</th>
                                <th class="text-end">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="cat" items="${categories}">
                                <tr>
                                    <td>
                                        <span class="edit-cat-label" data-cat-id="${cat.id}">
                                            <c:out value="${cat.name}"/>
                                        </span>
                                        <form method="post" action="${pageContext.request.contextPath}/admin/categories"
                                              class="edit-cat-form d-none" data-cat-id="${cat.id}">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="action" value="update">
                                            <input type="hidden" name="id" value="${cat.id}">
                                            <div class="input-group input-group-sm">
                                                <input type="text" name="name" class="form-control"
                                                       value="<c:out value='${cat.name}'/>" required minlength="2" maxlength="100">
                                                <button type="submit" class="btn btn-primary">
                                                    Lưu
                                                </button>
                                                <button type="button" class="btn btn-outline-paper btn-cancel-edit"
                                                        data-cat-id="${cat.id}">
                                                    Hủy
                                                </button>
                                            </div>
                                        </form>
                                    </td>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/properties?categoryId=${cat.id}"
                                           class="badge nd-badge-moss text-decoration-none" target="_blank">
                                            ${cat.propertyCount} tin
                                        </a>
                                    </td>
                                    <td class="text-end text-nowrap">
                                        <button type="button" class="btn btn-sm btn-outline-primary btn-edit-cat"
                                                data-cat-id="${cat.id}">
                                            Sửa
                                        </button>
                                        <form method="post" action="${pageContext.request.contextPath}/admin/categories" class="d-inline"
                                              onsubmit="return confirm('Xóa danh mục \'${cat.name}\'?');">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="id" value="${cat.id}">
                                            <button type="submit" class="btn btn-sm btn-outline-terracotta" title="Xóa">
                                                <i class="bi bi-trash"></i>
                                            </button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty categories}">
                                <tr><td colspan="3" class="text-center py-3 text-muted">Chưa có danh mục nào.</td></tr>
                            </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

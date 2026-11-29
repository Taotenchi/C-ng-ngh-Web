<%-- FILE: src/main/webapp/WEB-INF/views/public/properties.jsp --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Danh sách bất động sản" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="container py-3">
    <div class="row g-4">
        <!-- Bộ lọc bên trái -->
        <div class="col-lg-3">
            <div class="card sticky-lg-top">
                <div class="card-header fw-bold py-2 px-3">
                    Bộ lọc tìm kiếm
                </div>
                <div class="card-body p-3">
                    <form method="get" action="${pageContext.request.contextPath}/properties" id="filterForm">
                        <div class="mb-3">
                            <label class="form-label small mb-1">Từ khóa</label>
                            <input type="text" name="keyword" class="form-control form-control-sm"
                                   value="<c:out value='${filter.keyword}'/>"
                                   placeholder="Tiêu đề, đường, quận...">
                        </div>

                        <div class="mb-3">
                            <label class="form-label small mb-1">Loại giao dịch</label>
                            <select name="type" class="form-select form-select-sm">
                                <option value="">Tất cả</option>
                                <option value="SALE" ${filter.type eq 'SALE' ? 'selected' : ''}>Nhà đất bán</option>
                                <option value="RENT" ${filter.type eq 'RENT' ? 'selected' : ''}>Nhà đất cho thuê</option>
                            </select>
                        </div>

                        <div class="mb-3">
                            <label class="form-label small mb-1">Danh mục</label>
                            <select name="categoryId" class="form-select form-select-sm">
                                <option value="">Tất cả danh mục</option>
                                <c:forEach var="cat" items="${categories}">
                                    <option value="${cat.id}" ${filter.categoryId eq cat.id ? 'selected' : ''}>
                                        <c:out value="${cat.name}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="mb-3">
                            <label class="form-label small mb-1">Khu vực</label>
                            <select name="locationId" class="form-select form-select-sm">
                                <option value="">Tất cả khu vực</option>
                                <c:forEach var="loc" items="${locations}">
                                    <option value="${loc.id}" ${filter.locationId eq loc.id ? 'selected' : ''}>
                                        <c:out value="${loc.fullName}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="mb-3">
                            <label class="form-label small mb-1">Khoảng giá (VNĐ)</label>
                            <div class="row g-2">
                                <div class="col-6">
                                    <input type="number" name="minPrice" min="0" step="1000000"
                                           class="form-control form-control-sm" placeholder="Từ"
                                           value="<c:out value='${filter.minPrice}'/>">
                                </div>
                                <div class="col-6">
                                    <input type="number" name="maxPrice" min="0" step="1000000"
                                           class="form-control form-control-sm" placeholder="Đến"
                                           value="<c:out value='${filter.maxPrice}'/>">
                                </div>
                            </div>
                        </div>

                        <div class="mb-3">
                            <label class="form-label small mb-1">Diện tích (m²)</label>
                            <div class="row g-2">
                                <div class="col-6">
                                    <input type="number" name="minArea" min="0" step="1"
                                           class="form-control form-control-sm" placeholder="Từ"
                                           value="<c:out value='${filter.minArea}'/>">
                                </div>
                                <div class="col-6">
                                    <input type="number" name="maxArea" min="0" step="1"
                                           class="form-control form-control-sm" placeholder="Đến"
                                           value="<c:out value='${filter.maxArea}'/>">
                                </div>
                            </div>
                        </div>

                        <div class="mb-3">
                            <label class="form-label small mb-1">Phòng ngủ tối thiểu</label>
                            <select name="bedrooms" class="form-select form-select-sm">
                                <option value="">Bất kỳ</option>
                                <option value="1" ${filter.bedrooms eq 1 ? 'selected' : ''}>Từ 1 phòng ngủ</option>
                                <option value="2" ${filter.bedrooms eq 2 ? 'selected' : ''}>Từ 2 phòng ngủ</option>
                                <option value="3" ${filter.bedrooms eq 3 ? 'selected' : ''}>Từ 3 phòng ngủ</option>
                                <option value="4" ${filter.bedrooms eq 4 ? 'selected' : ''}>Từ 4 phòng ngủ</option>
                            </select>
                        </div>

                        <div class="mb-3">
                            <label class="form-label small mb-1">Sắp xếp theo</label>
                            <select name="sort" class="form-select form-select-sm">
                                <option value="newest" ${filter.sort eq 'newest' ? 'selected' : ''}>Mới nhất</option>
                                <option value="price_asc" ${filter.sort eq 'price_asc' ? 'selected' : ''}>Giá tăng dần</option>
                                <option value="price_desc" ${filter.sort eq 'price_desc' ? 'selected' : ''}>Giá giảm dần</option>
                                <option value="area_desc" ${filter.sort eq 'area_desc' ? 'selected' : ''}>Diện tích lớn nhất</option>
                                <option value="views_desc" ${filter.sort eq 'views_desc' ? 'selected' : ''}>Xem nhiều nhất</option>
                            </select>
                        </div>

                        <div class="d-grid gap-2">
                            <button type="submit" class="btn btn-primary btn-sm">
                                Áp dụng bộ lọc
                            </button>
                            <a href="${pageContext.request.contextPath}/properties" class="btn btn-outline-paper btn-sm">
                                Đặt lại
                            </a>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <!-- Danh sách kết quả -->
        <div class="col-lg-9">
            <div class="paper-card p-3 mb-3 d-flex justify-content-between align-items-center flex-wrap gap-2">
                <div>
                    <h4 class="fw-bold mb-0">Danh sách bất động sản</h4>
                    <span class="small text-muted">Tìm thấy <strong>${totalProperties}</strong> tin phù hợp (Trang ${filter.page}/${totalPages})</span>
                </div>
            </div>

            <c:set var="baseQuery" value="${filter.queryStringWithoutPage}"/>
            <c:set var="cardReturnUrl"
                   value="${not empty baseQuery ? '/properties?'.concat(baseQuery).concat('&page=').concat(filter.page) : '/properties?page='.concat(filter.page)}"
                   scope="request"/>

            <div class="row g-3">
                <c:forEach var="item" items="${properties}">
                    <div class="col-md-6 col-xl-4">
                        <c:set var="cardProp" value="${item}" scope="request"/>
                        <jsp:include page="/WEB-INF/views/common/property-card.jsp"/>
                    </div>
                </c:forEach>
                <c:if test="${empty properties}">
                    <div class="col-12">
                        <div class="paper-card p-5 text-center">
                            <h5 class="fw-bold mb-2">Không tìm thấy bất động sản phù hợp</h5>
                            <p class="text-muted small mb-3">Hãy thử nới lỏng điều kiện lọc giá, diện tích hoặc khu vực.</p>
                            <a href="${pageContext.request.contextPath}/properties" class="btn btn-primary btn-sm">
                                Xem tất cả tin đăng
                            </a>
                        </div>
                    </div>
                </c:if>
            </div>

            <!-- Phân trang giữ nguyên bộ lọc -->
            <c:if test="${totalPages > 1}">
                <nav class="mt-4" aria-label="Phân trang tin đăng">
                    <ul class="pagination justify-content-center">
                        <li class="page-item ${filter.page <= 1 ? 'disabled' : ''}">
                            <a class="page-link"
                               href="${pageContext.request.contextPath}/properties?${not empty baseQuery ? baseQuery.concat('&') : ''}page=${filter.page - 1}">
                                Trước
                            </a>
                        </li>
                        <c:forEach var="i" begin="1" end="${totalPages}">
                            <li class="page-item ${i eq filter.page ? 'active' : ''}">
                                <a class="page-link"
                                   href="${pageContext.request.contextPath}/properties?${not empty baseQuery ? baseQuery.concat('&') : ''}page=${i}">
                                    ${i}
                                </a>
                            </li>
                        </c:forEach>
                        <li class="page-item ${filter.page >= totalPages ? 'disabled' : ''}">
                            <a class="page-link"
                               href="${pageContext.request.contextPath}/properties?${not empty baseQuery ? baseQuery.concat('&') : ''}page=${filter.page + 1}">
                                Sau
                            </a>
                        </li>
                    </ul>
                </nav>
            </c:if>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

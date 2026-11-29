<%-- FILE: src/main/webapp/WEB-INF/views/user/property-form.jsp --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${isEdit ? 'Chỉnh sửa tin đăng' : 'Đăng tin bất động sản mới'}" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="container py-3">
    <div class="row justify-content-center">
        <div class="col-lg-10">
            <div class="card">
                <div class="card-header py-3 d-flex justify-content-between align-items-center">
                    <h3 class="section-title mb-0">
                        ${isEdit ? 'Chỉnh sửa tin đăng' : 'Đăng tin bất động sản mới'}
                    </h3>
                    <a href="${pageContext.request.contextPath}/user/my-properties" class="btn btn-outline-paper btn-sm">
                        Quay lại
                    </a>
                </div>

                <div class="card-body p-4">
                    <c:if test="${isEdit}">
                        <div class="alert alert-warning small">
                            Sau khi lưu thay đổi, tin đăng sẽ tự động chuyển về trạng thái <strong>Chờ duyệt</strong> để quản trị viên kiểm tra lại.
                        </div>
                    </c:if>

                    <form method="post"
                          action="${pageContext.request.contextPath}${isEdit ? '/user/property/edit' : '/user/property/new'}"
                          enctype="multipart/form-data"
                          id="propertyForm"
                          class="needs-validation" novalidate>
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                        <c:if test="${isEdit}">
                            <input type="hidden" name="id" value="${property.id}">
                        </c:if>

                        <div class="row g-3">
                            <div class="col-12">
                                <label for="propTitle" class="form-label small">Tiêu đề tin đăng *</label>
                                <input type="text" id="propTitle" name="title" class="form-control" required
                                       minlength="10" maxlength="200"
                                       value="<c:out value='${property.title}'/>"
                                       placeholder="Ví dụ: Bán căn hộ 2PN view sông Hàn trung tâm Hải Châu">
                                <div class="form-text">Từ 10 đến 200 ký tự.</div>
                            </div>

                            <div class="col-md-4">
                                <label for="propType" class="form-label small">Loại giao dịch *</label>
                                <select id="propType" name="type" class="form-select" required>
                                    <option value="SALE" ${property.type eq 'SALE' or empty property.type ? 'selected' : ''}>Nhà đất bán</option>
                                    <option value="RENT" ${property.type eq 'RENT' ? 'selected' : ''}>Nhà đất cho thuê</option>
                                </select>
                            </div>

                            <div class="col-md-4">
                                <label for="propCategory" class="form-label small">Danh mục *</label>
                                <select id="propCategory" name="categoryId" class="form-select" required>
                                    <option value="">-- Chọn danh mục --</option>
                                    <c:forEach var="cat" items="${categories}">
                                        <option value="${cat.id}" ${property.categoryId eq cat.id ? 'selected' : ''}>
                                            <c:out value="${cat.name}"/>
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>

                            <div class="col-md-4">
                                <label for="propLocation" class="form-label small">Khu vực *</label>
                                <select id="propLocation" name="locationId" class="form-select" required>
                                    <option value="">-- Chọn khu vực --</option>
                                    <c:forEach var="loc" items="${locations}">
                                        <option value="${loc.id}" ${property.locationId eq loc.id ? 'selected' : ''}>
                                            <c:out value="${loc.fullName}"/>
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>

                            <div class="col-md-6">
                                <label for="propPrice" class="form-label small">Giá (VNĐ) *</label>
                                <input type="number" id="propPrice" name="price" class="form-control" required
                                       min="1000" step="1000"
                                       value="<c:out value='${property.price}'/>"
                                       placeholder="Ví dụ: 3500000000 hoặc 15000000">
                                <div class="form-text">Nhập giá đầy đủ bằng VNĐ (ví dụ 2,5 tỷ = 2500000000).</div>
                            </div>

                            <div class="col-md-6">
                                <label for="propArea" class="form-label small">Diện tích (m²) *</label>
                                <input type="number" id="propArea" name="area" class="form-control" required
                                       min="1" step="0.1"
                                       value="<c:out value='${property.area}'/>"
                                       placeholder="Ví dụ: 85.5">
                            </div>

                            <div class="col-md-6">
                                <label for="propAddress" class="form-label small">Địa chỉ chi tiết *</label>
                                <input type="text" id="propAddress" name="address" class="form-control" required
                                       minlength="5" maxlength="255"
                                       value="<c:out value='${property.address}'/>"
                                       placeholder="Số nhà, tên đường...">
                            </div>

                            <div class="col-md-3">
                                <label for="propBedrooms" class="form-label small">Số phòng ngủ *</label>
                                <input type="number" id="propBedrooms" name="bedrooms" class="form-control" required
                                       min="0" max="50" value="${property.bedrooms}">
                            </div>

                            <div class="col-md-3">
                                <label for="propBathrooms" class="form-label small">Số phòng tắm *</label>
                                <input type="number" id="propBathrooms" name="bathrooms" class="form-control" required
                                       min="0" max="50" value="${property.bathrooms}">
                            </div>

                            <div class="col-12">
                                <label for="propDesc" class="form-label small">Mô tả chi tiết *</label>
                                <textarea id="propDesc" name="description" class="form-control" rows="5" required
                                          minlength="20" maxlength="5000"
                                          placeholder="Mô tả vị trí, tiện ích xung quanh, nội thất, pháp lý..."><c:out value="${property.description}"/></textarea>
                                <div class="form-text">Tối thiểu 20 ký tự, tối đa 5000 ký tự.</div>
                            </div>

                            <c:if test="${isEdit and not empty property.images}">
                                <div class="col-12">
                                    <label class="form-label small">Hình ảnh hiện tại</label>
                                    <div class="row g-3" id="existingImagesGrid">
                                        <c:forEach var="img" items="${property.images}">
                                            <div class="col-6 col-md-3">
                                                <div class="card h-100">
                                                    <img src="${pageContext.request.contextPath}${img.imageUrl}"
                                                         class="card-img-top" style="height: 120px; object-fit: cover;"
                                                         alt="Ảnh tin đăng"
                                                         onerror="this.src='${pageContext.request.contextPath}/assets/images/placeholder-property.jpg'">
                                                    <div class="card-body p-2 small">
                                                        <div class="form-check">
                                                            <input class="form-check-input" type="radio" name="coverImageId"
                                                                   id="cover_${img.id}" value="${img.id}" ${img.cover ? 'checked' : ''}>
                                                            <label class="form-check-label" for="cover_${img.id}">Ảnh bìa</label>
                                                        </div>
                                                        <div class="form-check text-terracotta">
                                                            <input class="form-check-input delete-img-checkbox" type="checkbox"
                                                                   name="deleteImageIds" id="del_${img.id}" value="${img.id}">
                                                            <label class="form-check-label" for="del_${img.id}">Xóa ảnh</label>
                                                        </div>
                                                    </div>
                                                </div>
                                            </div>
                                        </c:forEach>
                                    </div>
                                </div>
                            </c:if>

                            <div class="col-12">
                                <label for="propImages" class="form-label small">
                                    ${isEdit ? 'Tải thêm ảnh mới (tùy chọn)' : 'Hình ảnh bất động sản *'}
                                </label>
                                <input type="file" id="propImages" name="images" class="form-control" multiple
                                       accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp"
                                       ${isEdit ? '' : 'required'}
                                       data-existing-count="${isEdit and not empty property.images ? property.images.size() : 0}">
                                <div class="form-text">
                                    Tối đa 5 ảnh cho mỗi tin, dung lượng mỗi ảnh không quá 5MB (chỉ hỗ trợ JPG, PNG, WEBP).
                                </div>
                                <div id="imageValidationMsg" class="nd-field-error d-none"></div>
                                <div id="imagePreview" class="row g-2 mt-2"></div>
                            </div>
                        </div>

                        <div class="d-flex justify-content-end gap-2 mt-4 pt-3 border-top">
                            <a href="${pageContext.request.contextPath}/user/my-properties" class="btn btn-outline-paper">Hủy</a>
                            <button type="submit" class="btn btn-primary px-4">
                                ${isEdit ? 'Lưu thay đổi' : 'Đăng tin ngay'}
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

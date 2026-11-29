<%-- FILE: src/main/webapp/WEB-INF/views/public/property-detail.jsp --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${property.title}" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="container py-3">
    <nav aria-label="breadcrumb" class="mb-3">
        <ol class="breadcrumb small">
            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/home">Trang chủ</a></li>
            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/properties">Tin đăng</a></li>
            <li class="breadcrumb-item active" aria-current="page"><c:out value="${property.title}"/></li>
        </ol>
    </nav>

    <c:if test="${property.status ne 'APPROVED'}">
        <div class="alert alert-warning">
            Tin đăng này hiện có trạng thái <strong><c:out value="${property.statusLabel}"/></strong> nên chưa hiển thị công khai với khách.
        </div>
    </c:if>

    <div class="row g-4">
        <!-- Cột trái: Hình ảnh + thông tin chi tiết -->
        <div class="col-lg-8">
            <div class="card overflow-hidden mb-4">
                <c:choose>
                    <c:when test="${not empty property.images}">
                        <div id="propertyCarousel" class="carousel slide" data-bs-ride="false">
                            <div class="carousel-inner bg-dark">
                                <c:forEach var="img" items="${property.images}" varStatus="st">
                                    <div class="carousel-item ${st.first ? 'active' : ''}">
                                        <img src="${pageContext.request.contextPath}${img.imageUrl}"
                                             class="d-block w-100 detail-carousel-img"
                                             alt="<c:out value='${property.title}'/>"
                                             onerror="this.src='${pageContext.request.contextPath}/assets/images/placeholder-property.jpg'">
                                    </div>
                                </c:forEach>
                            </div>
                            <c:if test="${property.images.size() > 1}">
                                <button class="carousel-control-prev" type="button" data-bs-target="#propertyCarousel" data-bs-slide="prev">
                                    <span class="carousel-control-prev-icon" aria-hidden="true"></span>
                                    <span class="visually-hidden">Ảnh trước</span>
                                </button>
                                <button class="carousel-control-next" type="button" data-bs-target="#propertyCarousel" data-bs-slide="next">
                                    <span class="carousel-control-next-icon" aria-hidden="true"></span>
                                    <span class="visually-hidden">Ảnh tiếp</span>
                                </button>
                            </c:if>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <img src="${pageContext.request.contextPath}/assets/images/placeholder-property.jpg"
                             class="d-block w-100 detail-carousel-img" alt="Ảnh bất động sản">
                    </c:otherwise>
                </c:choose>

                <div class="card-body p-4">
                    <div class="d-flex flex-wrap justify-content-between align-items-start gap-2 mb-2">
                        <div class="d-flex gap-2">
                            <span class="badge ${property.type eq 'SALE' ? 'nd-badge-terracotta' : 'nd-badge-moss'}">
                                <c:out value="${property.typeLabel}"/>
                            </span>
                            <span class="badge nd-badge-neutral"><c:out value="${property.categoryName}"/></span>
                        </div>

                        <c:if test="${property.status eq 'APPROVED'}">
                            <c:choose>
                                <c:when test="${not empty sessionScope.currentUser}">
                                    <form method="post" action="${pageContext.request.contextPath}/user/favorite/toggle">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="propertyId" value="${property.id}">
                                        <input type="hidden" name="returnUrl" value="/property?id=${property.id}">
                                        <button type="submit"
                                                class="btn btn-sm ${isFavorite ? 'btn-terracotta' : 'btn-outline-terracotta'}">
                                            <i class="bi ${isFavorite ? 'bi-heart-fill' : 'bi-heart'} me-1"></i>
                                            ${isFavorite ? 'Đã lưu yêu thích' : 'Lưu yêu thích'}
                                        </button>
                                    </form>
                                </c:when>
                                <c:otherwise>
                                    <a href="${pageContext.request.contextPath}/login?redirect=/property?id=${property.id}"
                                       class="btn btn-sm btn-outline-terracotta">
                                        <i class="bi bi-heart me-1"></i>Lưu yêu thích
                                    </a>
                                </c:otherwise>
                            </c:choose>
                        </c:if>
                    </div>

                    <h2 class="fw-bold mb-2"><c:out value="${property.title}"/></h2>
                    <p class="text-muted mb-3">
                        <c:out value="${property.address}"/> (<c:out value="${property.fullLocation}"/>)
                    </p>

                    <div class="row g-3 paper-panel p-3 mb-4 text-center text-md-start">
                        <div class="col-6 col-md-3">
                            <div class="small text-muted">Mức giá</div>
                            <div class="property-price fs-5"><c:out value="${property.formattedPrice}"/></div>
                        </div>
                        <div class="col-6 col-md-3">
                            <div class="small text-muted">Diện tích</div>
                            <div class="fs-5 fw-bold"><c:out value="${property.formattedArea}"/></div>
                        </div>
                        <div class="col-6 col-md-3">
                            <div class="small text-muted">Phòng ngủ / WC</div>
                            <div class="fs-5 fw-bold">${property.bedrooms} PN / ${property.bathrooms} WC</div>
                        </div>
                        <div class="col-6 col-md-3">
                            <div class="small text-muted">Lượt xem</div>
                            <div class="fs-5 fw-bold">${property.views}</div>
                        </div>
                    </div>

                    <h5 class="fw-bold mb-2">Thông tin mô tả</h5>
                    <p class="mb-4" style="white-space: pre-line;"><c:out value="${property.description}"/></p>

                    <div class="border-top pt-3 small text-muted">
                        <span>Ngày đăng: <c:out value="${property.createdAtFormatted}"/></span>
                    </div>
                </div>
            </div>
        </div>

        <!-- Cột phải: Người đăng & Biểu mẫu liên hệ -->
        <div class="col-lg-4">
            <div class="card mb-4">
                <div class="card-body p-4">
                    <div class="mb-3">
                        <div class="small text-muted">Được đăng bởi</div>
                        <h6 class="fw-bold mb-0 fs-5"><c:out value="${property.ownerName}"/></h6>
                    </div>
                    <div class="d-grid gap-2">
                        <a href="tel:<c:out value='${property.ownerPhone}'/>" class="btn btn-primary">
                            Gọi <c:out value="${property.ownerPhone}"/>
                        </a>
                        <div class="small text-muted text-center">
                            <c:out value="${property.ownerEmail}"/>
                        </div>
                    </div>
                </div>
            </div>

            <div class="card" id="contactSection">
                <div class="card-header fw-bold py-3">
                    Gửi liên hệ tới người đăng
                </div>
                <div class="card-body p-4">
                    <c:choose>
                        <c:when test="${not empty sessionScope.currentUser}">
                            <form method="post" action="${pageContext.request.contextPath}/contact"
                                  class="needs-validation" novalidate>
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="propertyId" value="${property.id}">

                                <div class="mb-3">
                                    <label class="form-label small">Họ và tên *</label>
                                    <input type="text" name="senderName" class="form-control" required minlength="2" maxlength="100"
                                           value="<c:out value='${sessionScope.currentUser.fullName}'/>">
                                </div>
                                <div class="mb-3">
                                    <label class="form-label small">Số điện thoại *</label>
                                    <input type="tel" name="senderPhone" class="form-control" required
                                           pattern="^(0|\+84)(3|5|7|8|9)[0-9]{8}$"
                                           value="<c:out value='${sessionScope.currentUser.phone}'/>">
                                </div>
                                <div class="mb-3">
                                    <label class="form-label small">Email *</label>
                                    <input type="email" name="senderEmail" class="form-control" required
                                           value="<c:out value='${sessionScope.currentUser.email}'/>">
                                </div>
                                <div class="mb-3">
                                    <label class="form-label small">Lời nhắn *</label>
                                    <textarea name="message" class="form-control" rows="4" required minlength="10" maxlength="2000"
                                              placeholder="Tôi quan tâm bất động sản này và muốn đặt lịch xem nhà..."></textarea>
                                </div>
                                <button type="submit" class="btn btn-primary w-100">
                                    Gửi yêu cầu liên hệ
                                </button>
                            </form>
                        </c:when>
                        <c:otherwise>
                            <p class="small text-muted">
                                Vui lòng đăng nhập tài khoản thành viên để gửi tin nhắn liên hệ trực tiếp tới người đăng tin.
                            </p>
                            <a href="${pageContext.request.contextPath}/login?redirect=/property?id=${property.id}"
                               class="btn btn-primary w-100">
                                Đăng nhập để liên hệ
                            </a>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </div>

    <!-- Tin liên quan -->
    <c:if test="${not empty relatedProperties}">
        <div class="mt-5">
            <h3 class="section-title mb-3">Bất động sản liên quan</h3>
            <c:set var="cardReturnUrl" value="/property?id=${property.id}" scope="request"/>
            <div class="row g-3">
                <c:forEach var="item" items="${relatedProperties}">
                    <div class="col-md-4">
                        <c:set var="cardProp" value="${item}" scope="request"/>
                        <jsp:include page="/WEB-INF/views/common/property-card.jsp"/>
                    </div>
                </c:forEach>
            </div>
        </div>
    </c:if>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

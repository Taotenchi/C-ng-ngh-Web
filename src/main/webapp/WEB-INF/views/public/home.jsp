<%-- FILE: src/main/webapp/WEB-INF/views/public/home.jsp --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Trang chủ" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<section class="hero-editorial mb-4">
    <div class="container">
        <div class="row justify-content-center text-center mb-4">
            <div class="col-lg-8">
                <h1 class="display-5 mb-2">Tìm ngôi nhà phù hợp với bạn</h1>
                <p class="hero-subtitle mb-0">
                    Tin đăng mua bán và cho thuê bất động sản đã kiểm duyệt tại Đà Nẵng, Hà Nội, TP.HCM
                </p>
            </div>
        </div>

        <form action="${pageContext.request.contextPath}/properties" method="get"
              class="hero-search-box mx-auto">
            <div class="row g-2 align-items-end">
                <div class="col-md-4">
                    <label class="form-label small mb-1">Từ khóa</label>
                    <input type="text" name="keyword" class="form-control"
                           placeholder="Nhập tên đường, quận, dự án...">
                </div>
                <div class="col-md-2">
                    <label class="form-label small mb-1">Giao dịch</label>
                    <select name="type" class="form-select">
                        <option value="">Tất cả</option>
                        <option value="SALE">Mua bán</option>
                        <option value="RENT">Cho thuê</option>
                    </select>
                </div>
                <div class="col-md-3">
                    <label class="form-label small mb-1">Loại hình</label>
                    <select name="categoryId" class="form-select">
                        <option value="">Tất cả danh mục</option>
                        <c:forEach var="cat" items="${categories}">
                            <option value="${cat.id}"><c:out value="${cat.name}"/></option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-3">
                    <label class="form-label small mb-1">Khu vực</label>
                    <select name="locationId" class="form-select">
                        <option value="">Toàn quốc</option>
                        <c:forEach var="loc" items="${locations}">
                            <option value="${loc.id}"><c:out value="${loc.fullName}"/></option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-12 mt-3 d-flex justify-content-between align-items-center flex-wrap gap-2">
                    <div class="d-flex flex-wrap gap-2">
                        <c:forEach var="cat" items="${categories}">
                            <a href="${pageContext.request.contextPath}/properties?categoryId=${cat.id}"
                               class="category-chip">
                                <c:out value="${cat.name}"/> (${cat.propertyCount})
                            </a>
                        </c:forEach>
                    </div>
                    <button type="submit" class="btn btn-terracotta px-4">
                        Tìm kiếm
                    </button>
                </div>
            </div>
        </form>
    </div>
</section>

<div class="container">
    <c:set var="cardReturnUrl" value="/home" scope="request"/>

    <div class="d-flex justify-content-between align-items-end section-header">
        <div>
            <h2 class="section-title">Tin đăng mới nhất</h2>
            <p class="text-muted small mb-0">Bất động sản vừa được kiểm duyệt và cập nhật</p>
        </div>
        <a href="${pageContext.request.contextPath}/properties?sort=newest" class="btn btn-outline-primary btn-sm">
            Xem tất cả
        </a>
    </div>

    <div class="row g-3 mb-5">
        <c:forEach var="item" items="${latestProperties}">
            <div class="col-md-6 col-lg-4">
                <c:set var="cardProp" value="${item}" scope="request"/>
                <jsp:include page="/WEB-INF/views/common/property-card.jsp"/>
            </div>
        </c:forEach>
        <c:if test="${empty latestProperties}">
            <div class="col-12">
                <div class="paper-panel text-center py-4 text-muted">Chưa có tin đăng nào được duyệt.</div>
            </div>
        </c:if>
    </div>

    <div class="d-flex justify-content-between align-items-end section-header">
        <div>
            <h2 class="section-title">Bất động sản nổi bật</h2>
            <p class="text-muted small mb-0">Các tin đăng nhận được nhiều lượt xem nhất</p>
        </div>
        <a href="${pageContext.request.contextPath}/properties?sort=views_desc" class="btn btn-outline-primary btn-sm">
            Xem thêm
        </a>
    </div>

    <div class="row g-3">
        <c:forEach var="item" items="${featuredProperties}">
            <div class="col-md-6 col-lg-4">
                <c:set var="cardProp" value="${item}" scope="request"/>
                <jsp:include page="/WEB-INF/views/common/property-card.jsp"/>
            </div>
        </c:forEach>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

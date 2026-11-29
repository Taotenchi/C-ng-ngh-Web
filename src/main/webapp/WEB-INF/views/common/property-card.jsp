<%-- FILE: src/main/webapp/WEB-INF/views/common/property-card.jsp --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="p" value="${requestScope.cardProp}"/>
<c:set var="isFav" value="${not empty requestScope.favoriteIds and requestScope.favoriteIds.contains(p.id)}"/>

<div class="card h-100 property-card">
    <div class="property-img-wrapper">
        <a href="${pageContext.request.contextPath}/property?id=${p.id}" class="d-block w-100 h-100">
            <img src="${pageContext.request.contextPath}${p.displayCover}"
                 class="property-card-img"
                 alt="<c:out value='${p.title}'/>"
                 onerror="this.src='${pageContext.request.contextPath}/assets/images/placeholder-property.jpg'">
        </a>
        <span class="property-type-tag ${p.type eq 'SALE' ? 'property-type-sale' : 'property-type-rent'}">
            <c:out value="${p.type eq 'SALE' ? 'Bán' : 'Cho thuê'}"/>
        </span>

        <c:choose>
            <c:when test="${not empty sessionScope.currentUser}">
                <form method="post" action="${pageContext.request.contextPath}/user/favorite/toggle">
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="propertyId" value="${p.id}">
                    <input type="hidden" name="returnUrl" value="<c:out value='${requestScope.cardReturnUrl}'/>">
                    <button type="submit" class="property-fav-btn"
                            title="${isFav ? 'Bỏ yêu thích' : 'Lưu yêu thích'}">
                        <i class="bi ${isFav ? 'bi-heart-fill text-terracotta' : 'bi-heart'}"></i>
                    </button>
                </form>
            </c:when>
            <c:otherwise>
                <a href="${pageContext.request.contextPath}/login?redirect=/property?id=${p.id}"
                   class="property-fav-btn"
                   title="Đăng nhập để lưu yêu thích">
                    <i class="bi bi-heart"></i>
                </a>
            </c:otherwise>
        </c:choose>
    </div>

    <div class="card-body d-flex flex-column">
        <div class="property-category-label">
            <c:out value="${p.categoryName}"/>
        </div>
        <h6 class="property-title-clamp">
            <a href="${pageContext.request.contextPath}/property?id=${p.id}">
                <c:out value="${p.title}"/>
            </a>
        </h6>
        <div class="d-flex align-items-baseline justify-content-between gap-2 mb-1">
            <span class="property-price"><c:out value="${p.formattedPrice}"/></span>
            <span class="property-area-tag"><c:out value="${p.formattedArea}"/></span>
        </div>
        <div class="property-location">
            <c:out value="${p.fullLocation}"/>
        </div>
        <div class="mt-auto property-specs-row d-flex justify-content-between align-items-center">
            <span>${p.bedrooms} PN · ${p.bathrooms} WC · ${p.views} lượt xem</span>
            <span><c:out value="${p.createdDateFormatted}"/></span>
        </div>
    </div>
</div>

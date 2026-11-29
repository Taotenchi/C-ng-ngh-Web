<%-- FILE: src/main/webapp/WEB-INF/views/user/my-properties.jsp --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Tin đăng của tôi" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="container py-3">
    <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
        <div>
            <h2 class="section-title">Quản lý tin đăng cá nhân</h2>
            <p class="text-muted small mb-0">Theo dõi trạng thái duyệt, chỉnh sửa hoặc xóa tin bất động sản của bạn</p>
        </div>
        <a href="${pageContext.request.contextPath}/user/property/new" class="btn btn-primary">
            Đăng tin mới
        </a>
    </div>

    <div class="card mb-5">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light">
                    <tr>
                        <th>Tin đăng</th>
                        <th>Loại / Giá</th>
                        <th>Trạng thái</th>
                        <th>Lượt xem</th>
                        <th>Ngày đăng</th>
                        <th class="text-end">Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="p" items="${myProperties}">
                        <tr>
                            <td style="min-width: 280px;">
                                <div class="d-flex align-items-center gap-3">
                                    <img src="${pageContext.request.contextPath}${p.displayCover}"
                                         style="width: 72px; height: 54px; object-fit: cover; border-radius: 3px;"
                                         alt="<c:out value='${p.title}'/>"
                                         onerror="this.src='${pageContext.request.contextPath}/assets/images/placeholder-property.jpg'">
                                    <div>
                                        <a href="${pageContext.request.contextPath}/property?id=${p.id}"
                                           class="fw-semibold text-decoration-none text-dark d-block">
                                            <c:out value="${p.title}"/>
                                        </a>
                                        <small class="text-muted"><c:out value="${p.fullLocation}"/></small>
                                    </div>
                                </div>
                            </td>
                            <td>
                                <span class="badge ${p.type eq 'SALE' ? 'nd-badge-terracotta-soft' : 'nd-badge-soft'}">
                                    <c:out value="${p.type eq 'SALE' ? 'Bán' : 'Thuê'}"/>
                                </span>
                                <div class="fw-bold text-terracotta small mt-1"><c:out value="${p.formattedPrice}"/></div>
                            </td>
                            <td>
                                <span class="badge ${p.statusBadgeClass}">
                                    <c:out value="${p.statusLabel}"/>
                                </span>
                            </td>
                            <td>${p.views}</td>
                            <td class="small text-muted"><c:out value="${p.createdAtFormatted}"/></td>
                            <td class="text-end text-nowrap">
                                <a href="${pageContext.request.contextPath}/property?id=${p.id}"
                                   class="btn btn-sm btn-outline-paper">
                                    Xem
                                </a>
                                <a href="${pageContext.request.contextPath}/user/property/edit?id=${p.id}"
                                   class="btn btn-sm btn-outline-primary">
                                    Sửa
                                </a>
                                <form method="post" action="${pageContext.request.contextPath}/user/property/delete"
                                      class="d-inline"
                                      onsubmit="return confirm('Bạn có chắc chắn muốn xóa tin đăng này?');">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="id" value="${p.id}">
                                    <button type="submit" class="btn btn-sm btn-outline-terracotta" title="Xóa tin">
                                        <i class="bi bi-trash"></i>
                                    </button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty myProperties}">
                        <tr>
                            <td colspan="6" class="text-center py-4 text-muted">
                                Bạn chưa có tin đăng nào.
                                <a href="${pageContext.request.contextPath}/user/property/new">Đăng tin ngay</a>
                            </td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <!-- Danh sách liên hệ nhận được -->
    <div class="card">
        <div class="card-header fw-bold py-3">
            Yêu cầu liên hệ khách hàng gửi tới bạn (${receivedContacts.size()})
        </div>
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light">
                    <tr>
                        <th>Tin đăng</th>
                        <th>Người liên hệ</th>
                        <th>Nội dung</th>
                        <th>Thời gian</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="ct" items="${receivedContacts}">
                        <tr>
                            <td>
                                <a href="${pageContext.request.contextPath}/property?id=${ct.propertyId}"
                                   class="fw-semibold text-decoration-none">
                                    <c:out value="${ct.propertyTitle}"/>
                                </a>
                            </td>
                            <td>
                                <div class="fw-semibold"><c:out value="${ct.senderName}"/></div>
                                <div class="small text-muted">
                                    <c:out value="${ct.senderPhone}"/> | <c:out value="${ct.senderEmail}"/>
                                </div>
                            </td>
                            <td><c:out value="${ct.message}"/></td>
                            <td class="small text-muted text-nowrap"><c:out value="${ct.createdAtFormatted}"/></td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty receivedContacts}">
                        <tr>
                            <td colspan="4" class="text-center py-4 text-muted">Chưa có khách hàng nào gửi liên hệ.</td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

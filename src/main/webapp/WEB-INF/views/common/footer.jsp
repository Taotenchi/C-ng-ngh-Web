<%-- FILE: src/main/webapp/WEB-INF/views/common/footer.jsp --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="groupContactEmail" value="nhom.nhadatvn@example.edu.vn"/>
<c:set var="groupContactAddress" value="Đà Nẵng · Hà Nội · TP.HCM"/>
</main>
<footer class="nd-footer py-4 mt-5">
    <div class="container">
        <div class="row gy-3 align-items-center">
            <div class="col-md-6">
                <div class="nd-footer-brand mb-1">NhàĐấtVN</div>
                <p class="small mb-0 opacity-75">
                    Nền tảng kết nối mua bán, cho thuê bất động sản minh bạch tại Đà Nẵng, Hà Nội và TP.HCM.
                </p>
            </div>
            <div class="col-md-6 text-md-end small opacity-75">
                <div>Khu vực hoạt động: <c:out value="${groupContactAddress}"/></div>
                <div>Liên hệ nhóm phát triển: <c:out value="${groupContactEmail}"/></div>
            </div>
        </div>
    </div>
</footer>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>

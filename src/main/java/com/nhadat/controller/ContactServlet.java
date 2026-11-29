package com.nhadat.controller;

import com.nhadat.dao.ContactDAO;
import com.nhadat.dao.PropertyDAO;
import com.nhadat.model.Contact;
import com.nhadat.model.Property;
import com.nhadat.util.FlashUtil;
import com.nhadat.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Servlet nhận thông tin liên hệ từ người dùng đã đăng nhập tới người đăng tin.
 */
@WebServlet("/contact")
public class ContactServlet extends HttpServlet {

    private final PropertyDAO propertyDAO = new PropertyDAO();
    private final ContactDAO contactDAO = new ContactDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(true);
        Integer propertyId = ValidationUtil.parsePositiveInt(req.getParameter("propertyId"));
        if (propertyId == null) {
            FlashUtil.setError(session, "Tin đăng không hợp lệ.");
            resp.sendRedirect(req.getContextPath() + "/properties");
            return;
        }

        String senderName = ValidationUtil.trimToEmpty(req.getParameter("senderName"));
        String senderPhone = ValidationUtil.normalizePhone(req.getParameter("senderPhone"));
        String senderEmail = ValidationUtil.trimToEmpty(req.getParameter("senderEmail"));
        String message = ValidationUtil.trimToEmpty(req.getParameter("message"));

        String redirectBack = req.getContextPath() + "/property?id=" + propertyId + "#contactSection";

        if (senderName.length() < 2 || senderName.length() > 100) {
            FlashUtil.setError(session, "Họ tên người liên hệ phải từ 2 đến 100 ký tự.");
            resp.sendRedirect(redirectBack);
            return;
        }
        if (!ValidationUtil.isValidPhoneVN(senderPhone)) {
            FlashUtil.setError(session, "Số điện thoại Việt Nam không hợp lệ.");
            resp.sendRedirect(redirectBack);
            return;
        }
        if (!ValidationUtil.isValidEmail(senderEmail)) {
            FlashUtil.setError(session, "Email liên hệ không hợp lệ.");
            resp.sendRedirect(redirectBack);
            return;
        }
        if (message.length() < 10 || message.length() > 2000) {
            FlashUtil.setError(session, "Nội dung tin nhắn phải từ 10 đến 2000 ký tự.");
            resp.sendRedirect(redirectBack);
            return;
        }

        try {
            Property property = propertyDAO.findById(propertyId);
            if (property == null || !"APPROVED".equals(property.getStatus())) {
                FlashUtil.setError(session, "Tin đăng không tồn tại hoặc chưa được duyệt.");
                resp.sendRedirect(req.getContextPath() + "/properties");
                return;
            }

            Contact contact = new Contact();
            contact.setPropertyId(propertyId);
            contact.setSenderName(senderName);
            contact.setSenderPhone(senderPhone);
            contact.setSenderEmail(senderEmail);
            contact.setMessage(message);
            contactDAO.create(contact);

            FlashUtil.setSuccess(session, "Đã gửi thông tin liên hệ tới người đăng tin thành công!");
            resp.sendRedirect(req.getContextPath() + "/property?id=" + propertyId);
        } catch (SQLException e) {
            throw new ServletException("Lỗi lưu thông tin liên hệ.", e);
        }
    }
}

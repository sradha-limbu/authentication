package com.authentication.user.controller;

import com.authentication.Utils.CookieUtil;
import com.authentication.Utils.SessionUtil;
import com.authentication.user.dao.UserDAO;
import com.authentication.user.model.UserModel;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
public class LoginServlet extends HttpServlet {

    UserDAO userDAO=new UserDAO();
    String loginURL="/WEB-INF/pages/register.jsp";
    // Show login page
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher(loginURL).forward(req, resp);
    }

    // Handle login form submission
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");

        UserModel user = userDAO.getUserDetail(email);

        if (user == null) {
            req.setAttribute("email", "user not found!!");
            req.getRequestDispatcher(loginURL).forward(req, resp);
        }
        String hashPassword=user.getPassword();


        if (!BCrypt.checkpw(password, hashPassword)){
            req.setAttribute("ERROR","password incorrect");
            req.getRequestDispatcher(loginURL).forward(req,resp);
        } else {
            HttpSession session=req.getSession();
            session.setAttribute("user",user);

            Cookie cookie=new Cookie("email", user.getEmail());
            resp.addCookie(cookie);

            resp.sendRedirect(req.getContextPath()+"/");
        }

        SessionUtil.setUserSession(req,user);

        CookieUtil.addUserCookie(resp,user.getEmail());

        resp.sendRedirect(req.getContextPath()+"/");


    }

}
package com.authentication.user.controller;

import com.authentication.user.dao.UserDAO;
import com.authentication.user.model.UserModel;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
//@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    UserDAO userDAO=new UserDAO();
    String registerURL="/WEB-INF/pages/register.jsp";
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher(registerURL).forward(req,resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String name=req.getParameter("name");
        String email=req.getParameter("email");
        String password=req.getParameter("password");

        String salt= BCrypt.gensalt(12);
        String hashPassword=BCrypt.hashpw(password,salt);
        UserModel user=new UserModel();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(password);
        if(name.isEmpty()||email.isEmpty()||password.isEmpty()){
            req.setAttribute("error","Please fill all the fields");
            req.getRequestDispatcher(registerURL).forward(req,resp);
        }
        boolean isEmailExist=userDAO.isEmailExit(email);
        if(isEmailExist){
            req.setAttribute("error","Email already exists");
            req.getRequestDispatcher(registerURL).forward(req,resp);
        }
        boolean insertUser=userDAO.insertUser(user);
        if(insertUser){
            req.getRequestDispatcher("login.jsp").forward(req,resp);
        }else{
            req.setAttribute("error","Failed to register user");
            req.getRequestDispatcher(registerURL).forward(req,resp);
        }
    }
}
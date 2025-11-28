/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.gymsystem.controller;

import com.gymsystem.dao.UsuarioDAO;
import com.gymsystem.model.Usuario;
import com.gymsystem.util.SecurityUtil;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/**
 *
 * @author
 */
@WebServlet(name = "AuthServlet", urlPatterns = {"/auth"})
public class AuthServlet extends HttpServlet {
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String acao = request.getParameter("acao");
        
        if ("login".equals(acao)) {
            String email = request.getParameter("email");
            String senha = request.getParameter("senha");
            
            UsuarioDAO dao = new UsuarioDAO();
            Usuario usuario = dao.validarLogin(email, SecurityUtil.hashSenha(senha));
            
            if (usuario != null) {
                HttpSession session = request.getSession();
                session.setAttribute("usuarioLogado", usuario);
                response.sendRedirect("jsp/dashboard.jsp");
            } else {
                request.setAttribute("erro", "Credenciais inválidas");
                request.getRequestDispatcher("jsp/login.jsp").forward(request, response);
            }
        }
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String acao = request.getParameter("acao");
        if ("logout".equals(acao)) {
            request.getSession().invalidate();
            response.sendRedirect("jsp/login.jsp");
        }
    }
}
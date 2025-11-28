/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.gymsystem.controller;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 *
 * @author
 * 
 * Filtro que verifica se o usuário está logado antes de permitir o acesso a páginas restritas.
 */
@WebFilter(filterName = "AuthFilter", urlPatterns = {"/aluno/*", "/ficha", "/jsp/*"})
public class AuthFilter implements Filter {

    // Lista de caminhos que são públicos e não requerem autenticação
    private String[] publicPaths = {"/jsp/login.jsp", "/auth", "/css/style.css"};

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Inicialização do filtro (não é necessário código complexo aqui)
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession(false); // Não cria sessão se não existir
        
        String path = req.getRequestURI().substring(req.getContextPath().length());

        // 1. Verifica se o caminho atual é público
        boolean isPublicPath = false;
        for (String publicPath : publicPaths) {
            if (path.startsWith(publicPath)) {
                isPublicPath = true;
                break;
            }
        }
        
        // 2. Verifica se o usuário está logado (atributo "usuarioLogado" na sessão)
        boolean isLoggedIn = (session != null && session.getAttribute("usuarioLogado") != null);

        // Se o usuário não estiver logado E o caminho não for público (login, css, etc.)
        if (!isLoggedIn && !isPublicPath) {
            
            // Redireciona para a página de login
            // Usa o caminho absoluto para evitar erros de path relativo
            resp.sendRedirect(req.getContextPath() + "/jsp/login.jsp");
            
        } else {
            // Se estiver logado OU se for um caminho público, permite a continuação da requisição
            chain.doFilter(request, response);
        }
    }

    @Override
    public void destroy() {
        // Limpeza do filtro
    }
}
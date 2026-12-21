package com.synth.servlet;


import com.synth.dao.UtilisateurDAO;
import com.synth.model.Utilisateur;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;


@WebServlet("/auth")
public class AuthServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
     private final UtilisateurDAO userDAO = new UtilisateurDAO();
     
     @Override
      protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
             String action = req.getParameter("action");
             if ("logout".equals(action)) {
                 HttpSession session = req.getSession(false);
                 if (session != null) session.invalidate();
                 resp.sendRedirect(req.getContextPath() + "/auth");
                 return;
                 }
             req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, resp);
             }
     
     
     @Override
     protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
         req.setCharacterEncoding("UTF-8");
         String action = req.getParameter("action");
         try {
             if ("register".equals(action)) {
                 Utilisateur u = new Utilisateur();
                 u.setNom(req.getParameter("nom"));
                 u.setEmail(req.getParameter("email"));
                 u.setMotDePasse(req.getParameter("motDePasse"));
                 u.setTelephone(req.getParameter("telephone"));
                 userDAO.inscrire(u);
                 req.setAttribute("succes", "Compte créé ! Connectez-vous.");
                 req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, resp);
                 } else {
                     Utilisateur u = userDAO.authentifier(req.getParameter("email"),
                             req.getParameter("motDePasse"));
                     if (u != null) {
                         req.getSession().setAttribute("utilisateur", u);
                         resp.sendRedirect(req.getContextPath() + "/terrains");
                         } else {
                             req.setAttribute("erreur", "Email ou mot de passe incorrect.");
                             req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, resp);
                             }
                     }
             } catch (Exception e) {
                 req.setAttribute("erreur", "Erreur : " + e.getMessage());
                 req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, resp);
                 }
         }
     }

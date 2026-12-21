
package com.synth.servlet;

import com.synth.dao.TerrainDAO;
import com.synth.model.Terrain;
import com.synth.model.Utilisateur;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;

@WebServlet("/terrains")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 2, // 2 Mo
    maxFileSize = 1024 * 1024 * 10,      // 10 Mo
    maxRequestSize = 1024 * 1024 * 50    // 50 Mo
)
public class TerrainServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
    private final TerrainDAO terrainDAO = new TerrainDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Utilisateur u = (Utilisateur) req.getSession().getAttribute("utilisateur");
            String action = req.getParameter("action");

            if ("supprimer".equals(action) && u != null && "ADMIN".equals(u.getRole())) {
                terrainDAO.supprimer(Integer.parseInt(req.getParameter("id")));
                resp.sendRedirect(req.getContextPath() + "/terrains");
                return;
            }

            req.setAttribute("terrains", terrainDAO.listerTous());
            req.getRequestDispatcher("/WEB-INF/jsp/terrains.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        Utilisateur u = (Utilisateur) req.getSession().getAttribute("utilisateur");
        if (u == null || !"ADMIN".equals(u.getRole())) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        try {
            String action = req.getParameter("action");

            // Cas 1 : Changement rapide de statut depuis la liste Admin
            if ("changerStatut".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                String nouveauStatut = req.getParameter("statut");
                Terrain t = terrainDAO.trouverParId(id);
                if (t != null) {
                    t.setStatut(nouveauStatut);
                    terrainDAO.modifier(t);
                }
                resp.sendRedirect(req.getContextPath() + "/terrains");
                return;
            }
            
            // Cas 2 : Modification complète d'un terrain (Admin)
            if ("modifier".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                Terrain t = terrainDAO.trouverParId(id);
                if (t != null) {
                    t.setNom(req.getParameter("nom"));
                    t.setFormatJeu(req.getParameter("formatJeu"));
                    t.setTarifHoraire(Double.parseDouble(req.getParameter("tarifHoraire")));
                    t.setStatut(req.getParameter("statut"));

                    // On ne remplace la photo que si l'admin en a choisi une nouvelle
                    Part filePart = req.getPart("photo");
                    if (filePart != null && filePart.getSize() > 0) {
                        String originalName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
                        String nomFichier = System.currentTimeMillis() + "_" + originalName;

                        String uploadPath = getServletContext().getRealPath("") + File.separator + "uploads";
                        File uploadDir = new File(uploadPath);
                        if (!uploadDir.exists()) uploadDir.mkdirs();

                        filePart.write(uploadPath + File.separator + nomFichier);
                        t.setPhoto(nomFichier);
                    }
                    terrainDAO.modifier(t);
                }
                resp.sendRedirect(req.getContextPath() + "/terrains");
                return;
            }


            // Cas 3 : Ajout d'un nouveau terrain avec photo et statut
            Terrain t = new Terrain();
            t.setNom(req.getParameter("nom"));
            t.setFormatJeu(req.getParameter("formatJeu"));
            t.setTarifHoraire(Double.parseDouble(req.getParameter("tarifHoraire")));

            // Gestion du statut (DISPONIBLE par défaut si vide)
            String statut = req.getParameter("statut");
            t.setStatut((statut != null && !statut.isEmpty()) ? statut : "DISPONIBLE");

            // Gestion de l'upload de la photo
            Part filePart = req.getPart("photo");
            String nomFichier = "default-terrain.jpg";

            if (filePart != null && filePart.getSize() > 0) {
                String originalName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
                nomFichier = System.currentTimeMillis() + "_" + originalName;

                String uploadPath = getServletContext().getRealPath("") + File.separator + "uploads";
                File uploadDir = new File(uploadPath);
                if (!uploadDir.exists()) uploadDir.mkdirs();

                filePart.write(uploadPath + File.separator + nomFichier);
            }
            t.setPhoto(nomFichier);

            terrainDAO.ajouter(t);
            resp.sendRedirect(req.getContextPath() + "/terrains");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}

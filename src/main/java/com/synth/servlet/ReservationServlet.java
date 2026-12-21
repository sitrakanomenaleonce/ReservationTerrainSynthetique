
package com.synth.servlet;

import com.synth.dao.ReservationDAO;
import com.synth.dao.TerrainDAO;
import com.synth.model.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.Date;
import java.sql.Time;
import java.time.Duration;
import java.time.LocalTime;

@WebServlet("/reservations")
public class ReservationServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
    private final ReservationDAO resDAO = new ReservationDAO();
    private final TerrainDAO terrainDAO = new TerrainDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur u = (Utilisateur) req.getSession().getAttribute("utilisateur");
        if (u == null) {
            resp.sendRedirect(req.getContextPath() + "/auth");
            return;
        }
        try {
            if ("annuler".equals(req.getParameter("action"))) {
                resDAO.annuler(Integer.parseInt(req.getParameter("id")));
                resp.sendRedirect(req.getContextPath() + "/reservations");
                return;
            }
            Integer filtreClient = "ADMIN".equals(u.getRole()) ? null : u.getId();
            req.setAttribute("reservations", resDAO.listerReservations(filtreClient));
            req.setAttribute("terrains", terrainDAO.listerDisponibles());
            req.getRequestDispatcher("/WEB-INF/jsp/reservations.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur u = (Utilisateur) req.getSession().getAttribute("utilisateur");
        if (u == null) {
            resp.sendRedirect(req.getContextPath() + "/auth");
            return;
        }
        try {
            int idTerrain = Integer.parseInt(req.getParameter("idTerrain"));
            Date dateRes = Date.valueOf(req.getParameter("dateRes"));
            LocalTime hDebut = LocalTime.parse(req.getParameter("heureDebut"));
            LocalTime hFin = LocalTime.parse(req.getParameter("heureFin"));

            long minutes = Duration.between(hDebut, hFin).toMinutes();
            if (minutes <= 0) {
                throw new Exception("L'heure de fin doit être après l'heure de début.");
            }

            Terrain t = terrainDAO.trouverParId(idTerrain);
            if (t == null) {
                throw new Exception("Terrain introuvable.");
            }
            double montant = (minutes / 60.0) * t.getTarifHoraire();

            Reservation r = new Reservation();
            r.setIdUtilisateur(u.getId());
            r.setIdTerrain(idTerrain);
            r.setDateRes(dateRes);
            r.setHeureDebut(Time.valueOf(hDebut));
            r.setHeureFin(Time.valueOf(hFin));
            r.setMontantTotal(montant);

            resDAO.creerReservation(r);
            resp.sendRedirect(req.getContextPath() + "/reservations");
        } catch (Exception e) {
            try {
                req.setAttribute("erreur", e.getMessage());
                Integer filtreClient = "ADMIN".equals(u.getRole()) ? null : u.getId();
                req.setAttribute("reservations", resDAO.listerReservations(filtreClient));
                req.setAttribute("terrains", terrainDAO.listerDisponibles());
                req.getRequestDispatcher("/WEB-INF/jsp/reservations.jsp").forward(req, resp);
            } catch (Exception ex) {
                throw new ServletException(ex);
            }
        }
    }
}


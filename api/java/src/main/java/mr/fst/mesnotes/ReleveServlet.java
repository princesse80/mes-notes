package mr.fst.mesnotes;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/releve")
public class ReleveServlet extends HttpServlet {

    private final NoteDao dao = new NoteDao();

    private void afficher(HttpServletRequest req, HttpServletResponse resp,
                          int etudiant) throws IOException {
        try {
            req.setAttribute("etudiant", etudiant);
            req.setAttribute("notes", dao.parEtudiant(etudiant));
            req.getRequestDispatcher("/WEB-INF/releve.jsp")
               .forward(req, resp);
        } catch (SQLException e) {
            e.printStackTrace();
            resp.sendError(500);
        } catch (jakarta.servlet.ServletException e) {
            throw new IOException(e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        try {
            int etudiant = Integer.parseInt(req.getParameter("etudiant"));
            afficher(req, resp, etudiant);
        } catch (NumberFormatException e) {
            resp.sendError(400);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        req.setCharacterEncoding("UTF-8");

        int etudiant;
        try {
            etudiant = Integer.parseInt(req.getParameter("etudiant"));
        } catch (NumberFormatException e) {
            resp.sendError(400);
            return;
        }

        try {
            int matiereId = Integer.parseInt(req.getParameter("matiereId"));
            double valeur = Double.parseDouble(req.getParameter("valeur"));
            String commentaire = req.getParameter("commentaire");

            if (commentaire == null) commentaire = "";

            if (matiereId < 1 || matiereId > 5
                    || !Double.isFinite(valeur)
                    || valeur < 0 || valeur > 20
                    || commentaire.length() > 500) {
                throw new IllegalArgumentException("Données invalides.");
            }

            dao.ajouter(etudiant, matiereId, valeur, commentaire);
            resp.sendRedirect("releve?etudiant=" + etudiant);

        } catch ( IllegalArgumentException e) {
            resp.setStatus(400);
            req.setAttribute("erreur", "Données invalides.");
            afficher(req, resp, etudiant);

        } catch (SQLException e) {
            e.printStackTrace();
            resp.sendError(500);
        }
    }
}



package mr.fst.mesnotes;

import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

@WebServlet("/api/notes")
public class NotesServlet extends HttpServlet {

    private final NoteDao dao = new NoteDao();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        resp.setContentType("application/json;charset=UTF-8");

        int etudiantId;

        try {
            etudiantId = Integer.parseInt(req.getParameter("etudiant"));
        } catch (NumberFormatException e) {
            resp.setStatus(400);
            resp.getWriter().write(gson.toJson(Map.of(
                "erreur", "validation",
                "message", "Paramètre etudiant invalide."
            )));
            return;
        }

        try {
            resp.getWriter().write(
                gson.toJson(dao.parEtudiant(etudiantId))
            );
        } catch (SQLException e) {
            e.printStackTrace();
            resp.setStatus(500);
            resp.getWriter().write(gson.toJson(Map.of(
                "erreur", "interne",
                "message", "Erreur interne."
            )));
        }
    }
}

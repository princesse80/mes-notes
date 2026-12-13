package mr.fst.mesnotes;

import java.sql.*;
import java.util.*;

public class NoteDao {

    public List<Map<String, Object>> parEtudiant(int etudiantId)
            throws SQLException {

        List<Map<String, Object>> notes = new ArrayList<>();

        String sql = "SELECT id, etudiant_id, matiere_id, valeur, commentaire "
                   + "FROM note WHERE etudiant_id = ?";

        try (Connection connexion = Base.connexion();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setInt(1, etudiantId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> note = new HashMap<>();
                    note.put("id", rs.getInt("id"));
                    note.put("etudiantId", rs.getInt("etudiant_id"));
                    note.put("matiereId", rs.getInt("matiere_id"));
                    note.put("valeur", rs.getDouble("valeur"));
                    note.put("commentaire", rs.getString("commentaire"));
                    notes.add(note);
                }
            }
        }

        return notes;
    }

    public void ajouter(int etudiantId, int matiereId,
                        double valeur, String commentaire)
            throws SQLException {

        String sql = "INSERT INTO note "
                   + "(etudiant_id, matiere_id, valeur, commentaire) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection connexion = Base.connexion();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setInt(1, etudiantId);
            ps.setInt(2, matiereId);
            ps.setDouble(3, valeur);
            ps.setString(4, commentaire);
            ps.executeUpdate();
        }
    }
}



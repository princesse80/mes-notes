package mr.fst.mesnotes;

import com.google.gson.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

@WebServlet("/api/decisions/*")
public class DecisionServlet extends HttpServlet {

    private final DecisionDao dao = new DecisionDao();
    private final Gson gson = new Gson();

    private void json(HttpServletResponse resp,
                      int code, Object data)
            throws IOException {

        resp.setStatus(code);
        resp.setContentType("application/json;charset=UTF-8");
        gson.toJson(data, resp.getWriter());
    }

    private void erreur(HttpServletResponse resp,
                        int code,
                        String message,
                        Map<String, String> champs)
            throws IOException {

        Map<String, Object> resultat =
                new LinkedHashMap<>();

        resultat.put("erreur",
            code == 400 ? "validation" : "erreur");

        resultat.put("message", message);
        resultat.put("champs", champs);

        json(resp, code, resultat);
    }

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws IOException {

        if (req.getPathInfo() != null
                && !"/".equals(req.getPathInfo())) {

            erreur(resp, 404, "Route introuvable.",
                   Collections.emptyMap());
            return;
        }

        try {
            json(resp, 200, dao.aTraiter());

        } catch (SQLException e) {
            e.printStackTrace();

            erreur(resp, 500, "Erreur interne.",
                   Collections.emptyMap());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req,
                         HttpServletResponse resp)
            throws IOException {

        String path = req.getPathInfo();
        int id;

        if (path == null || !path.matches("/[0-9]+")) {
            erreur(resp, 400, "Identifiant invalide.",
                   Map.of("id", "Entier requis."));
            return;
        }

        try {
            id = Integer.parseInt(path.substring(1));

            if (id <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {
            erreur(resp, 400, "Identifiant invalide.",
                   Map.of("id", "Entier positif requis."));
            return;
        }

        JsonObject corps;

        try {
            JsonElement element =
                JsonParser.parseReader(req.getReader());

            if (!element.isJsonObject()) {
                throw new IllegalArgumentException();
            }

            corps = element.getAsJsonObject();

        } catch (JsonParseException |
                 IllegalArgumentException |
                 IllegalStateException e) {

            erreur(resp, 400, "JSON mal formé.",
                   Map.of("json", "Objet JSON requis."));
            return;
        }

        Map<String, String> champs =
                new LinkedHashMap<>();

        String statut = texte(corps, "statut");
        String reponse = texte(corps, "reponse");

        if (statut == null ||
                !(statut.equals("acceptee")
                || statut.equals("refusee"))) {

            champs.put("statut",
                       "Utiliser acceptee ou refusee.");
        }

        if (reponse == null ||
                reponse.isBlank() ||
                reponse.length() > 500) {

            champs.put("reponse",
                       "Texte non vide de 500 caractères maximum.");
        }

        Double nouvelleValeur = null;

        if (corps.has("nouvelleValeur")) {

            JsonElement v = corps.get("nouvelleValeur");
            boolean valide = false;

            if (v != null &&
                v.isJsonPrimitive() &&
                v.getAsJsonPrimitive().isNumber()) {

                try {
                    java.math.BigDecimal decimal =
                        new java.math.BigDecimal(
                            v.getAsString());

                    valide =
                        decimal.compareTo(
                            java.math.BigDecimal.ZERO) >= 0
                        &&
                        decimal.compareTo(
                            new java.math.BigDecimal("20")) <= 0
                        &&
                        decimal.stripTrailingZeros().scale() <= 2;

                    if (valide) {
                        nouvelleValeur = decimal.doubleValue();
                    }

                } catch (NumberFormatException ignored) {
                    // Erreur de validation ci-dessous
                }
            }

            if (!valide) {
                champs.put("nouvelleValeur",
                    "Nombre entre 0 et 20, "
                    + "deux décimales maximum.");
            }

            if ("refusee".equals(statut)) {
                champs.put("nouvelleValeur",
                    "Interdite si la réclamation est refusée.");
            }
        }

        if (!champs.isEmpty()) {
            erreur(resp, 400, "Champs invalides.", champs);
            return;
        }

        try {
            json(resp, 200,
                 dao.decider(id, statut,
                             reponse, nouvelleValeur));

        } catch (DecisionDao.DecisionException e) {
            erreur(resp, e.code, e.getMessage(),
                   Collections.emptyMap());

        } catch (SQLException e) {
            e.printStackTrace();

            erreur(resp, 500, "Erreur interne.",
                   Collections.emptyMap());
        }
    }

    private String texte(JsonObject objet, String champ) {

        JsonElement valeur = objet.get(champ);

        if (valeur == null ||
            !valeur.isJsonPrimitive() ||
            !valeur.getAsJsonPrimitive().isString()) {
            return null;
        }

        return valeur.getAsString();
    }
}

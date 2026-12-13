
package mr.fst.mesnotes;

import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MissingServletRequestParameterException;

@RestControllerAdvice
public class GestionErreurs {

    private ResponseEntity<Map<String, Object>> erreur(
            HttpStatus statut, String code, String message,
            Map<String, String> champs) {

        return ResponseEntity.status(statut).body(Map.of(
                "erreur", code,
                "message", message,
                "champs", champs
        ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validation(
            MethodArgumentNotValidException ex) {

        Map<String, String> champs = new java.util.LinkedHashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(e ->
                champs.put(e.getField(),
                        e.getDefaultMessage() == null
                                ? "Valeur invalide"
                                : e.getDefaultMessage()));

        return erreur(HttpStatus.BAD_REQUEST, "validation",
                "Données invalides", champs);
    }

    @ExceptionHandler({
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            HttpMessageNotReadableException.class
    })
    public ResponseEntity<Map<String, Object>> requete(Exception ex) {
        return erreur(HttpStatus.BAD_REQUEST, "requete_invalide",
                "Requête invalide", Map.of());
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, Object>> introuvable(
            NoSuchElementException ex) {
        return erreur(HttpStatus.NOT_FOUND, "introuvable",
                "Ressource introuvable", Map.of());
    }

    @ExceptionHandler(DonneeInvalide.class)
    public ResponseEntity<Map<String, Object>> donnee(
            DonneeInvalide ex) {
        return erreur(HttpStatus.BAD_REQUEST, "donnee_invalide",
                ex.getMessage(), Map.of());
    }
}

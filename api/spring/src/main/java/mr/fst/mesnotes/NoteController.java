
package mr.fst.mesnotes;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;


@RestController
public class NoteController {

    private final NoteService service;

    public NoteController(NoteService service) {
        this.service = service;
    }

    @GetMapping("/api/notes")
    public List<NoteVue> notes(@RequestParam Long etudiant) {
        return service.notesEtudiant(etudiant);
    }

    @GetMapping("/api/notes/{id}")
    public NoteVue note(@PathVariable Long id) {
        return service.note(id);
    }

    @GetMapping("/api/etudiants/{id}/moyenne")
    public NoteService.Moyenne moyenne(@PathVariable Long id) {
        return service.moyenne(id);
    }



    @PostMapping("/api/notes")
    public ResponseEntity<NoteVue> publier(
            @Valid @RequestBody NouvelleNote demande) {

        NoteVue resultat = service.publier(demande);

        return ResponseEntity
                .created(URI.create("/api/notes/" + resultat.id()))
                .body(resultat);
    }

    @PatchMapping("/api/notes/{id}")
    public NoteVue corriger(
            @PathVariable Long id,
            @RequestBody Correction correction) {

        return service.corriger(id, correction);
    }

    @DeleteMapping("/api/notes/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {

        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }

}

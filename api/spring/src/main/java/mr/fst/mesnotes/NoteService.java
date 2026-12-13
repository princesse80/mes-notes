
package mr.fst.mesnotes;

import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NoteService {

    private final NoteRepository notes;
    private final MatiereRepository matieres;

    public NoteService(NoteRepository notes, MatiereRepository matieres) {
        this.notes = notes;
        this.matieres = matieres;
    }

    public List<NoteVue> notesEtudiant(Long etudiantId) {
        return notes.findByEtudiantIdOrderById(etudiantId)
                .stream()
                .map(NoteVue::de)
                .toList();
    }

    public NoteVue note(Long id) {
        return NoteVue.de(notes.findById(id)
                .orElseThrow(NoSuchElementException::new));
    }

    public record Moyenne(Double moyenne, boolean admis) {}

    public Moyenne moyenne(Long etudiantId) {
        Double resultat = notes.moyenne(etudiantId);

        if (resultat == null) {
            return new Moyenne(null, false);
        }

        double arrondi = Math.round(resultat * 100.0) / 100.0;
        return new Moyenne(arrondi, arrondi >= 10);
    }

   
    public NoteVue publier(NouvelleNote demande) {
         Matiere matiere = matieres.findById(demande.matiereId())
               .orElseThrow(() -> new DonneeInvalide("Matière inconnue"));

         Note note = new Note(
              demande.etudiantId(),
              matiere,
              demande.valeur(),
              demande.commentaire()
         );

         return NoteVue.de(notes.save(note));
    }

    @Transactional
    public NoteVue corriger(Long id, Correction correction) {
         Note note = notes.findById(id)
               .orElseThrow(NoSuchElementException::new);

         note.setValeur(correction.valeur());

         return NoteVue.de(note);
    }

    public void supprimer(Long id) {
         Note note = notes.findById(id)
               .orElseThrow(NoSuchElementException::new);

         notes.delete(note);
    }


}

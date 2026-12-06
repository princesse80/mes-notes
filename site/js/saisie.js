async function chargerEtudiants() {
    try {
        const etudiants = await appeler("/api/etudiants");
        const liste = document.querySelector("#etudiantId");

        liste.replaceChildren();

        etudiants.forEach(etudiant => {
            const option = document.createElement("option");
            option.value = etudiant.id;
            option.textContent = etudiant.nom;
            liste.append(option);
        });
    } catch (err) {
        document.querySelector("#message").textContent = err.message;
    }
}

chargerEtudiants();

const formulaire = document.querySelector("#saisie");

formulaire.addEventListener("submit", async (event) => {
    event.preventDefault();

    const corps = {
        etudiantId: Number(formulaire.elements.etudiantId.value),
        matiereId: Number(formulaire.elements.matiereId.value),
        valeur: Number(formulaire.elements.valeur.value),
        commentaire: formulaire.elements.commentaire.value
    };

    try {
            const note = await appeler("/api/notes", {
                  methode: "POST",
                  corps: corps
            });

            document.querySelector("#message").textContent =
                  `Note publiée (n° ${note.id})`;

            formulaire.reset();

    } catch (err) {
    const message = document.querySelector("#message");

    if (err.statut === 400 && err.champs) {
        message.textContent = Object.entries(err.champs)
            .map(([champ, erreur]) => `${champ} : ${erreur}`)
            .join(" ; ");
    } else {
        message.textContent = err.message;
    }
}

});

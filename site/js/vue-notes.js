const Vue = {
    afficherNotes(notes, nomMatiere, estInsuffisante) {
        const cartes = document.getElementById("cartes");
        cartes.replaceChildren();

        notes.forEach(n => {
            const carte = document.createElement("article");
            carte.className = "carte";

            const titre = document.createElement("h2");
            titre.textContent = nomMatiere(n.matiereId);

            const valeur = document.createElement("p");
            valeur.textContent = `${n.valeur}/20`;

            const commentaire = document.createElement("p");
            commentaire.textContent = n.commentaire ?? "";

            carte.append(titre, valeur, commentaire);

            if (estInsuffisante(n)) {
                carte.classList.add("insuffisant");

                const indication = document.createElement("p");
                indication.textContent = "(insuffisant)";
                carte.append(indication);
            }

            cartes.append(carte);
        });
    },

    annoncer(texte) {
        const banniere = document.getElementById("banniere");
        banniere.textContent = texte;
        banniere.hidden = false;

        setTimeout(() => {
            banniere.hidden = true;
        }, 5000);
    },

    erreur(texte) {
        document.getElementById("message").textContent = texte;
    }
};

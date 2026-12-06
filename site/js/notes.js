if (!sessionStorage.getItem("jeton")) {
    location.href = "index.html";
} else {
    afficherNotes();
}

async function afficherNotes() {
    const matieres = await appeler("/api/matieres");
    const notes = await appeler("/api/notes");

    const cartes = document.querySelector("#cartes");
    cartes.replaceChildren(); // Supprimer les trois cartes d'exemple

    function nomMatiere(id) {
        const matiere = matieres.find(m => m.id === id);
        return matiere ? matiere.intitule : "Matière inconnue";
    }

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

    if (n.valeur < 10) {
        carte.classList.add("insuffisant");

        const indication = document.createElement("p");
        indication.textContent = "(insuffisant)";
        carte.append(indication);
    }

    cartes.append(carte);
});
}


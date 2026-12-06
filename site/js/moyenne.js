if (!sessionStorage.getItem("jeton")) {
    location.href = "index.html";
} else {
    afficherMoyenne();
}

async function afficherMoyenne() {
    try {
        const utilisateur = JSON.parse(
            sessionStorage.getItem("utilisateur")
        );

        const donnees = await appeler(
            `/api/etudiants/${utilisateur.id}/moyenne`
        );

        document.querySelector("#moyenne").textContent =
            `Moyenne générale : ${donnees.moyenne}/20`;

        document.querySelector("#resultat").textContent =
            donnees.admis ? "Résultat : Admis" : "Résultat : Non admis";

    } catch (err) {
        document.querySelector("#message").textContent = err.message;
    }
}

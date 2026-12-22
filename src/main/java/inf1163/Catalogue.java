package inf1163;

import java.sql.Connection;
import java.sql.SQLException;

/** Recherche les exemplaires catalogués et leur disponibilité actuelle. */
final class Catalogue {
    private final Connection connexion;

    Catalogue(Connection connexion) {
        this.connexion = connexion;
    }

    Exemplaire rechercherExemplaire(String codeRFID) throws SQLException {
        String sql = """
                SELECT e.rfid, l.titre, l.auteur, l.edition, l.annee_parution, l.nombre_pages,
                       NOT EXISTS (
                           SELECT 1 FROM emprunts p
                           WHERE p.exemplaire_rfid = e.rfid AND p.retourne_le IS NULL
                       ) AS disponible
                FROM exemplaires e JOIN livres l ON l.id = e.livre_id
                WHERE e.rfid = ?
                """;
        try (var requete = connexion.prepareStatement(sql)) {
            requete.setString(1, codeRFID);
            try (var resultat = requete.executeQuery()) {
                if (!resultat.next()) {
                    return null;
                }
                Livre livre = new Livre(resultat.getString("titre"), resultat.getString("auteur"),
                        resultat.getString("edition"), resultat.getInt("annee_parution"),
                        resultat.getInt("nombre_pages"));
                return new Exemplaire(resultat.getString("rfid"), livre, resultat.getBoolean("disponible"));
            }
        }
    }
}

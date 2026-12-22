package inf1163;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

/** Requêtes SQLite utilisées par la borne. */
final class BaseBibliotheque {
    private final Connection connexion;

    BaseBibliotheque(Connection connexion) {
        this.connexion = connexion;
    }

    Usager rechercherUsager(String numeroCompte) throws SQLException {
        String sql = """
                SELECT id, numero_compte, nom, pin_hash, courriel, abonnement_expire_le
                FROM usagers WHERE numero_compte = ?
                """;
        try (var requete = connexion.prepareStatement(sql)) {
            requete.setString(1, numeroCompte);
            try (var resultat = requete.executeQuery()) {
                if (!resultat.next()) {
                    return null;
                }
                String expiration = resultat.getString("abonnement_expire_le");
                return new Usager(resultat.getLong("id"), resultat.getString("numero_compte"),
                        resultat.getString("nom"), resultat.getString("pin_hash"),
                        resultat.getString("courriel"), expiration == null ? null : LocalDate.parse(expiration));
            }
        }
    }

    /** SQLite décide de la disponibilité au moment de l’insertion. */
    boolean enregistrerEmprunt(Usager usager, Emprunt emprunt) throws SQLException {
        String sql = """
                INSERT INTO emprunts (usager_id, exemplaire_rfid, emprunte_le, retour_prevu_le)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (exemplaire_rfid) WHERE retourne_le IS NULL DO NOTHING
                """;
        try (var requete = connexion.prepareStatement(sql)) {
            requete.setLong(1, usager.id());
            requete.setString(2, emprunt.exemplaire().codeRFID());
            requete.setString(3, emprunt.dateEmprunt().toString());
            requete.setString(4, emprunt.dateRetourPrevue().toString());
            return requete.executeUpdate() == 1;
        }
    }
}

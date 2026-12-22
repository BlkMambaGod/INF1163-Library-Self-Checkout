package inf1163;

import java.security.GeneralSecurityException;
import java.sql.SQLException;
import java.time.LocalDate;

/** Contrôleur du cas d’utilisation « Emprunter documents ». */
final class Borne {
    private final BaseBibliotheque base;
    private final Catalogue catalogue;
    private final int dureePretJours;
    private TransactionEmprunt transactionCourante;
    private int rfidInvalides;

    Borne(BaseBibliotheque base, Catalogue catalogue, int dureePretJours) {
        this.base = base;
        this.catalogue = catalogue;
        this.dureePretJours = dureePretJours;
    }

    String identifierUsager(String numCompte, String nip)
            throws SQLException, GeneralSecurityException {
        Usager usager = base.rechercherUsager(numCompte);
        if (usager == null || !usager.verifierNIP(nip)) {
            return "Numéro de compte ou NIP incorrect.";
        }
        if (usager.abonnementExpireLe() != null
                && usager.abonnementExpireLe().isBefore(LocalDate.now())) {
            return "Abonnement expiré. Adressez-vous au personnel.";
        }
        transactionCourante = new TransactionEmprunt(usager);
        return "Bienvenue, " + usager.nom() + ".";
    }

    boolean sessionOuverte() {
        return transactionCourante != null;
    }

    String saisirExemplaire(String codeRFID) throws SQLException {
        if (saisieBloquee()) {
            return "Saisie bloquée. Demandez l’assistance d’un employé.";
        }
        if (!codeRFID.matches("[0-9]{8}")) {
            return signalerRfidInvalide("Le RFID doit contenir huit chiffres.");
        }
        Exemplaire exemplaire = catalogue.rechercherExemplaire(codeRFID);
        if (exemplaire == null) {
            return signalerRfidInvalide("Exemplaire introuvable.");
        }
        rfidInvalides = 0;
        if (transactionCourante.contientExemplaire(codeRFID)) {
            return "Exemplaire déjà enregistré dans cette session.";
        }
        if (!exemplaire.disponible()) {
            return "Exemplaire indisponible.";
        }
        LocalDate aujourdHui = LocalDate.now();
        Emprunt emprunt = new Emprunt(exemplaire, aujourdHui, aujourdHui.plusDays(dureePretJours));
        if (!base.enregistrerEmprunt(transactionCourante.usager(), emprunt)) {
            return "Exemplaire indisponible.";
        }
        transactionCourante.ajouterEmprunt(emprunt);
        return "%s — retour le %s — total de la session : %d".formatted(
                exemplaire.livre().titre(), emprunt.dateRetourPrevue(),
                transactionCourante.getNombreEmprunts());
    }

    private String signalerRfidInvalide(String message) {
        rfidInvalides++;
        return saisieBloquee() ? message + " Saisie bloquée. Demandez l’assistance d’un employé." : message;
    }

    boolean saisieBloquee() {
        return rfidInvalides >= 3;
    }

    TransactionEmprunt terminerSaisie() {
        return transactionCourante;
    }

    Recu choisirRecu(String typeRecu) {
        return transactionCourante.creerRecu(typeRecu);
    }

    void fermerSession() {
        transactionCourante = null;
        rfidInvalides = 0;
    }
}

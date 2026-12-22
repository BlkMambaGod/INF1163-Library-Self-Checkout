package inf1163;

import java.time.LocalDate;
import java.util.List;

/** Reçu facultatif produit à la clôture de la transaction. */
record Recu(String modeRecu, LocalDate dateEmission, String numeroTransaction,
            List<Emprunt> emprunts) {
    String genererContenu() {
        StringBuilder texte = new StringBuilder()
                .append("Reçu ").append(modeRecu).append(" — ").append(dateEmission)
                .append(System.lineSeparator())
                .append("Transaction ").append(numeroTransaction).append(System.lineSeparator());
        for (Emprunt emprunt : emprunts) {
            texte.append(emprunt.exemplaire().livre().titre())
                    .append(" — RFID ").append(emprunt.exemplaire().codeRFID())
                    .append(" — retour le ").append(emprunt.dateRetourPrevue())
                    .append(System.lineSeparator());
        }
        return texte.toString();
    }
}

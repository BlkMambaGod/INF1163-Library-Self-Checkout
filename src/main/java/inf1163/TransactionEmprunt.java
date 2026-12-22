package inf1163;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Regroupe en mémoire les prêts enregistrés pendant une session de la borne. */
final class TransactionEmprunt {
    private final String numeroTransaction = UUID.randomUUID().toString();
    private final LocalDate dateTransaction = LocalDate.now();
    private final Usager usager;
    private final List<Emprunt> emprunts = new ArrayList<>();

    TransactionEmprunt(Usager usager) {
        this.usager = usager;
    }

    Usager usager() {
        return usager;
    }

    void ajouterEmprunt(Emprunt emprunt) {
        emprunts.add(emprunt);
    }

    boolean contientExemplaire(String codeRFID) {
        return emprunts.stream().anyMatch(e -> e.exemplaire().codeRFID().equals(codeRFID));
    }

    int getNombreEmprunts() {
        return emprunts.size();
    }

    List<Emprunt> getEmprunts() {
        return List.copyOf(emprunts);
    }

    Recu creerRecu(String typeRecu) {
        return new Recu(typeRecu, dateTransaction, numeroTransaction, getEmprunts());
    }
}

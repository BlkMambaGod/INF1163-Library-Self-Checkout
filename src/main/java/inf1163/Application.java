package inf1163;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Scanner;

/** Interface console du prototype. La saisie au clavier simule le lecteur RFID. */
public final class Application {
    private static final int DUREE_PRET_JOURS = 21;

    private Application() {}

    public static void main(String[] args) {
        Path fichier = Path.of(args.length == 0 ? "data/bibliotheque.db" : args[0]);
        if (!Files.isRegularFile(fichier)) {
            System.err.println("Base introuvable : " + fichier.toAbsolutePath());
            System.exit(1);
        }
        try (var connexion = DriverManager.getConnection("jdbc:sqlite:" + fichier.toAbsolutePath());
             var clavier = new Scanner(System.in)) {
            try (var reglage = connexion.createStatement()) {
                reglage.execute("PRAGMA foreign_keys = ON");
                reglage.execute("PRAGMA busy_timeout = 5000");
            }
            Borne borne = new Borne(new BaseBibliotheque(connexion), new Catalogue(connexion), DUREE_PRET_JOURS);
            accueillirUsagers(borne, clavier);
        } catch (SQLException | GeneralSecurityException e) {
            System.err.println("Impossible de terminer l’opération : " + e.getMessage());
            System.exit(1);
        }
    }

    private static void accueillirUsagers(Borne borne, Scanner clavier)
            throws SQLException, GeneralSecurityException {
        while (true) {
            System.out.println("\n=== Borne de prêt ===");
            System.out.print("Numéro de compte (Entrée pour quitter) : ");
            if (!clavier.hasNextLine()) {
                return;
            }
            String compte = clavier.nextLine().strip();
            if (compte.isEmpty()) {
                return;
            }
            System.out.print("NIP : ");
            if (!clavier.hasNextLine()) {
                return;
            }
            System.out.println(borne.identifierUsager(compte, clavier.nextLine()));
            if (borne.sessionOuverte()) {
                traiterSession(borne, clavier);
                borne.fermerSession();
            }
        }
    }

    private static void traiterSession(Borne borne, Scanner clavier) throws SQLException {
        while (!borne.saisieBloquee()) {
            System.out.print("RFID à 8 chiffres (Entrée pour terminer, ? pour simuler un échec de lecture) : ");
            if (!clavier.hasNextLine()) {
                return;
            }
            String rfid = clavier.nextLine().strip();
            if (rfid.isEmpty()) {
                break;
            }
            if (rfid.equals("?")) {
                System.out.println("Échec de lecture. Saisissez le RFID à huit chiffres manuellement.");
                continue;
            }
            System.out.println(borne.saisirExemplaire(rfid));
        }
        if (borne.saisieBloquee()) {
            System.out.print("Assistance simulée : appuyez sur Entrée pour revenir à l’accueil. ");
            if (clavier.hasNextLine()) {
                clavier.nextLine();
            }
            return;
        }

        TransactionEmprunt transaction = borne.terminerSaisie();
        int total = transaction.getNombreEmprunts();
        if (total == 0) {
            System.out.println("Aucun emprunt enregistré.");
            return;
        }
        System.out.println("\nRécapitulatif — " + total + " exemplaire(s)");
        for (Emprunt emprunt : transaction.getEmprunts()) {
            System.out.println(emprunt.exemplaire().livre().titre() + " — retour le " + emprunt.dateRetourPrevue());
        }
        proposerRecu(borne, transaction.usager(), clavier);
    }

    private static void proposerRecu(Borne borne, Usager usager, Scanner clavier) {
        boolean imprimer = !Boolean.getBoolean("borne.impression.indisponible");
        boolean envoyer = !Boolean.getBoolean("borne.courriel.indisponible")
                && usager.courriel() != null && !usager.courriel().isBlank();
        if (!imprimer && !envoyer) {
            System.out.println("Aucun mode de reçu disponible. Les prêts sont enregistrés.");
            return;
        }
        while (true) {
            System.out.print("Reçu : 1. Imprimé   2. Courriel   0. Sans reçu : ");
            if (!clavier.hasNextLine()) {
                return;
            }
            switch (clavier.nextLine().strip()) {
                case "", "0" -> { return; }
                case "1" -> {
                    if (!imprimer) {
                        System.out.println("Impression indisponible. Choisissez le courriel ou aucun reçu.");
                        continue;
                    }
                    System.out.println("Impression simulée");
                    System.out.print(borne.choisirRecu("imprimé").genererContenu());
                    return;
                }
                case "2" -> {
                    if (!envoyer) {
                        System.out.println("Courriel indisponible. Choisissez un reçu imprimé ou aucun reçu.");
                    } else {
                        System.out.println("Envoi simulé à " + usager.courriel());
                        System.out.print(borne.choisirRecu("par courriel").genererContenu());
                        return;
                    }
                }
                default -> System.out.println("Choisissez 1, 2 ou 0.");
            }
        }
    }
}

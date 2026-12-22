package inf1163;

import java.time.LocalDate;

/** Prêt d’un exemplaire avec sa date de retour prévue. */
record Emprunt(Exemplaire exemplaire, LocalDate dateEmprunt, LocalDate dateRetourPrevue) {}

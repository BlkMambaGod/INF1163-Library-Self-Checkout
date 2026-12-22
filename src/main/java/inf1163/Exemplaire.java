package inf1163;

/** Copie physique identifiée par son RFID, zéros initiaux compris. */
record Exemplaire(String codeRFID, Livre livre, boolean disponible) {}

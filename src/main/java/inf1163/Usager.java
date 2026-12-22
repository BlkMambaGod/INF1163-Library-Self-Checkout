package inf1163;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.HexFormat;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Compte lu dans SQLite. Le NIP saisi est vérifié contre son empreinte. */
record Usager(long id, String numeroCompte, String nom, String pinHash,
              String courriel, LocalDate abonnementExpireLe) {
    boolean verifierNIP(String nip) throws GeneralSecurityException {
        if (!nip.matches("[0-9]{5}")) {
            return false;
        }
        String[] champs = pinHash.split("\\$", -1);
        if (champs.length != 4 || !champs[0].equals("pbkdf2_sha256")) {
            throw new IllegalStateException("Format d’empreinte du NIP inconnu.");
        }
        byte[] sel = HexFormat.of().parseHex(champs[2]);
        byte[] attendue = HexFormat.of().parseHex(champs[3]);
        PBEKeySpec spec = new PBEKeySpec(nip.toCharArray(), sel,
                Integer.parseInt(champs[1]), 256);
        try {
            byte[] calculee = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
            return MessageDigest.isEqual(attendue, calculee);
        } finally {
            spec.clearPassword();
        }
    }
}

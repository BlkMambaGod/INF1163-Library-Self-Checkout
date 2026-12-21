-- INF1163 — Borne de prêt en libre-service
-- SQLite : activer les clés étrangères sur chaque connexion, y compris en Java.
PRAGMA foreign_keys = ON;

BEGIN;

CREATE TABLE IF NOT EXISTS usagers (
    id INTEGER PRIMARY KEY,
    numero_compte TEXT NOT NULL UNIQUE,
    nom TEXT NOT NULL,
    -- L'application valide un NIP de cinq chiffres et conserve son empreinte.
    pin_hash TEXT NOT NULL,
    courriel TEXT,
    abonnement_expire_le TEXT
);

CREATE TABLE IF NOT EXISTS livres (
    id INTEGER PRIMARY KEY,
    titre TEXT NOT NULL,
    auteur TEXT NOT NULL,
    edition TEXT NOT NULL,
    annee_parution INTEGER NOT NULL CHECK (annee_parution > 0),
    nombre_pages INTEGER NOT NULL CHECK (nombre_pages > 0)
);

CREATE TABLE IF NOT EXISTS exemplaires (
    -- Le RFID est du texte pour conserver les zéros au début du code.
    rfid TEXT NOT NULL PRIMARY KEY
        CHECK (length(rfid) = 8 AND rfid NOT GLOB '*[^0-9]*'),
    livre_id INTEGER NOT NULL REFERENCES livres (id)
);

CREATE TABLE IF NOT EXISTS emprunts (
    id INTEGER PRIMARY KEY,
    usager_id INTEGER NOT NULL REFERENCES usagers (id),
    exemplaire_rfid TEXT NOT NULL REFERENCES exemplaires (rfid),
    -- Les dates sont fournies par Java au format AAAA-MM-JJ.
    emprunte_le TEXT NOT NULL,
    retour_prevu_le TEXT NOT NULL CHECK (retour_prevu_le >= emprunte_le),
    retourne_le TEXT CHECK (retourne_le >= emprunte_le)
);

-- Un emprunt est actif tant que sa date de retour effective est absente.
-- Deux copies d'un même livre peuvent être prêtées, chacune avec son RFID.
CREATE UNIQUE INDEX IF NOT EXISTS un_emprunt_actif_par_exemplaire
    ON emprunts (exemplaire_rfid)
    WHERE retourne_le IS NULL;

COMMIT;

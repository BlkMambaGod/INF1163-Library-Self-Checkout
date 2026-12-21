-- INF1163 — Données de départ de la borne de prêt
-- À exécuter une fois sur une base vide, après schema.sql.
-- Comptes de démonstration : sara123 / 12345 et oscar456 / 67890.
-- Pour Java, pin_hash suit le format pbkdf2_sha256$itérations$selHex$empreinteHex.
-- PBKDF2WithHmacSHA256 produit une empreinte de 256 bits à partir du NIP
-- et du sel décodé en octets. Les comptes et courriels servent aux essais.
PRAGMA foreign_keys = ON;
BEGIN;

INSERT INTO usagers (numero_compte, nom, pin_hash, courriel, abonnement_expire_le)
VALUES
    ('sara123', 'Sara', 'pbkdf2_sha256$600000$f98a74bed1600946e7bb53bc452fc138$4a833d4d9ca375a777111e40a79b0a5ff6ce28a4d587f7946327790f3daa3dcc', 'sara@example.test', date('now', '+1 year')),
    ('oscar456', 'Oscar', 'pbkdf2_sha256$600000$335ce3877c597d17a29f3adcb9c516e0$592c789bc0dbd1fc929d0e3711f6fc3da83c0dc7ec93cdd731dd2daae345ecce', 'oscar@example.test', date('now', '+1 year'));

-- Les deux premières notices reprennent les exemples de l’énoncé.
-- Les huit autres notices sont fictives et servent aux essais.
INSERT INTO livres (id, titre, auteur, edition, annee_parution, nombre_pages)
VALUES
    (1, 'La peste', 'Albert Camus', 'Gallimard', 1947, 336),
    (2, 'Les misérables', 'Victor Hugo', 'Folio Junior', 2011, 291),
    (3, 'Les jardins du fleuve', 'Lina Diallo', 'Éditions du Rivage', 2019, 232),
    (4, 'La carte des marées', 'Émile Nadeau', 'Éditions du Rivage', 2021, 184),
    (5, 'Un hiver à la gare', 'Nora Cissé', 'Éditions Boréales du Lac', 2020, 210),
    (6, 'Le carnet des oiseaux', 'Maya Tremblay', 'Éditions Boréales du Lac', 2018, 156),
    (7, 'Le pont de verre', 'Samir Bensaïd', 'Éditions du Sentier', 2022, 278),
    (8, 'La forêt aux mille cartes', 'Inès Sarr', 'Éditions du Sentier', 2023, 194),
    (9, 'Une lumière sur la baie', 'Anaïs Roy', 'Éditions de la Clairière', 2024, 248),
    (10, 'Les pages du dimanche', 'Karim Fall', 'Éditions de la Clairière', 2025, 216);

-- Les deux premiers RFID identifient deux copies du même livre.
INSERT INTO exemplaires (rfid, livre_id)
VALUES
    ('00123456', 1),
    ('00123457', 1),
    ('00789012', 2),
    ('00000003', 3),
    ('00000004', 4),
    ('00000005', 5),
    ('00000006', 6),
    ('00000007', 7),
    ('00000008', 8),
    ('00000009', 9),
    ('00000010', 10);

-- Les emprunts sont créés lors de l’utilisation de la borne.
COMMIT;

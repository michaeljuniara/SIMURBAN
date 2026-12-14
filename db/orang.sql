DROP TABLE IF EXISTS warga;
DROP TABLE IF EXISTS petugas;
DROP TABLE IF EXISTS admin;
DROP TYPE IF EXISTS status_keaktifan_enum;

CREATE TYPE status_keaktifan_enum AS ENUM ('aktif', 'non_aktif');
CREATE TABLE admin (
    id_admin SERIAL PRIMARY KEY,
    nama VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    no_telepon VARCHAR(15) UNIQUE,
    CONSTRAINT chk_admin_telp CHECK (no_telepon IS NULL OR no_telepon ~ '^08[0-9]{8,13}$')
);
CREATE TABLE petugas (
    id_petugas SERIAL PRIMARY KEY,
    nama VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    no_telepon VARCHAR(15) UNIQUE,
    status_keaktifan status_keaktifan_enum NOT NULL DEFAULT 'aktif',
    updated_by_admin INT REFERENCES admin(id_admin) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_petugas_telp CHECK (no_telepon IS NULL OR no_telepon ~ '^08[0-9]{8,13}$')
);
CREATE TABLE warga (
    nik CHAR(16) PRIMARY KEY,
    nama VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    no_telepon VARCHAR(15) UNIQUE,
    status_keaktifan status_keaktifan_enum NOT NULL DEFAULT 'aktif',
    updated_by_admin INT DEFAULT NULL REFERENCES admin(id_admin) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_warga_nik CHECK (nik ~ '^[0-9]{16}$'),
    CONSTRAINT chk_warga_telp CHECK (no_telepon IS NULL OR no_telepon ~ '^08[0-9]{8,13}$')
);

INSERT INTO admin (nama, email, password, no_telepon) VALUES
    ('Silas Brady', 'pretium.neque.morbi@admin.simurban.com', 'VNX53RPI8NA', '085723311387'),
    ('Phillip Green', 'elit.pharetra.ut@admin.simurban.com', 'IFG59URU2KJ', '081789372036'),
    ('Lois Morrison', 'ultrices@admin.simurban.com', 'BIR75UYM5KO', '081236338411'),
    ('Cameran Maxwell', 'interdum.sed@admin.simurban.com', 'UDF62EMF7TZ', '085753646874'),
    ('Damian Macias', 'morbi.neque.tellus@admin.simurban.com', 'JHL05SGO9SI', '081712427515');

INSERT INTO petugas (nama, email, password, no_telepon, status_keaktifan, updated_by_admin) VALUES
    ('Ishmael Bates', 'scelerisque@petugas.simurban.com', 'MLJ44EUC7XV', '085786682371', 'aktif', 1),
    ('Frances Bowen', 'dolor.nulla.semper@petugas.simurban.com', 'IIR52QCK9OT', '081721460807', 'aktif', 1),
    ('Jennifer David', 'id@petugas.simurban.com', 'XXJ23WBY8LK', '085721922807', 'aktif', 1),
    ('Hashim Hinton', 'eu.arcu.morbi@petugas.simurban.com', 'SWI00LYG3PL', '085757142657', 'aktif', 3),
    ('Armando Merrill', 'vehicula.pellentesque.tincidunt@petugas.simurban.com', 'EMC11ITN4QU', '085767003822', 'aktif', 3),
    ('Jamalia Ferrell', 'feugiat.metus@petugas.simurban.com', 'NJQ23THU9XU', '081712313006', 'aktif', 4),
    ('Lesley Jennings', 'molestie.sodales@petugas.simurban.com', 'CQD35PSW1BT', '081213271101', 'non_aktif', 4),
    ('Uma Mcfadden', 'vulputate.dui.nec@petugas.simurban.com', 'AWR27LXH4XZ', '081242772044', 'aktif', 5),
    ('Sheila Beck', 'placerat.velit.quisque@petugas.simurban.com', 'RKK63UHH0ND', '081253375660', 'aktif', 5),
    ('Caleb Mcgee', 'lorem.auctor@petugas.simurban.com', 'PQL98WYM7EC', '081245680386', 'non_aktif', 5);

INSERT INTO warga (nik, nama, email, password, no_telepon, status_keaktifan, updated_by_admin) VALUES
    ('2450262838189853', 'Jenette Harrell', 'dictum.eu.placerat@hotmail.net', 'HCC55YNI8QD', '085750816662', 'aktif', NULL),
    ('9285302286657158', 'Norman Davis', 'sed.hendrerit@outlook.com', 'JMC15SME8CN', '085774546647', 'aktif', NULL),
    ('3852790343881925', 'Dominique Beasley', 'arcu.aliquam.ultrices@aol.couk', 'BMN25KFJ5JU', '081745574351', 'aktif', NULL),
    ('5924868649012157', 'Griffin Chapman', 'duis.elementum.dui@yahoo.ca', 'NIT64JOE1BK', '085731712016', 'aktif', NULL),
    ('0425151161520886', 'Cailin Carr', 'vitae.purus.gravida@hotmail.org', 'BDC98UQD8SF', '085705161141', 'aktif', NULL),
    ('9955147143067216', 'Alana Sanders', 'sed.turpis@yahoo.ca', 'YGE52EGP3FR', '081716186835', 'aktif', NULL),
    ('5866875416870827', 'Kirestin Herman', 'pharetra.sed@google.ca', 'CMH34WSZ7HE', '081745502238', 'aktif', NULL),
    ('4821439564228418', 'Lawrence Travis', 'eleifend.nec@google.couk', 'GYQ89LRV3YO', '081261434868', 'aktif', NULL),
    ('4703054999835732', 'Shaeleigh Bowman', 'nostra.per@outlook.couk', 'ADL81GQR5OG', '081768563780', 'aktif', NULL),
    ('3986881049353893', 'Rhea Farmer', 'ac.turpis@hotmail.couk', 'TNM69KCZ1VQ', '081701426255', 'non_aktif', 1),
    ('1326454992917855', 'Doris Orr', 'mi.ac.mattis@outlook.edu', 'WTK65XBB1NB', '081274834365', 'aktif', NULL),
    ('7162175718034508', 'Irene Buckner', 'habitant@aol.net', 'SUR33KJR1ES', '081258351025', 'non_aktif', 3),
    ('4806105415077938', 'Gay Velez', 'ut@google.net', 'THY38WXO4WW', '081724621510', 'aktif', NULL),
    ('2520712036261465', 'Linus Byrd', 'non.luctus.sit@google.net', 'CWL45JED1VF', '085763681857', 'non_aktif', 4),
    ('2254561965602113', 'Colleen Dunlap', 'et.rutrum@aol.edu', 'OBZ24HKV4HB', '081781467825', 'aktif', NULL);
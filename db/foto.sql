DROP TABLE IF EXISTS foto_penanganan_bencana;
DROP TABLE IF EXISTS foto_laporan_bencana;
DROP TABLE IF EXISTS foto_pengumuman;
DROP TABLE IF EXISTS foto;

CREATE TABLE foto ( 
    id_foto SERIAL PRIMARY KEY,
    foto TEXT NOT NULL
);
CREATE TABLE foto_laporan_bencana (
    id_foto INT NOT NULL,
    id_laporan_bencana INT NOT NULL,
    PRIMARY KEY (id_foto, id_laporan_bencana),
    CONSTRAINT fk_flb_foto
        FOREIGN KEY (id_foto) REFERENCES foto(id_foto)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_flb_laporan
        FOREIGN KEY (id_laporan_bencana) REFERENCES laporan_bencana(id_laporan_bencana)
        ON UPDATE CASCADE ON DELETE CASCADE
);
CREATE TABLE foto_penanganan_bencana (
    id_foto INT NOT NULL,
    id_laporan_penanganan_bencana INT NOT NULL,
    PRIMARY KEY (id_foto, id_laporan_penanganan_bencana),
    CONSTRAINT fk_fpb_foto
        FOREIGN KEY (id_foto) REFERENCES foto(id_foto)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_fpb_penanganan
        FOREIGN KEY (id_laporan_penanganan_bencana) REFERENCES laporan_penanganan_bencana(id_laporan_penanganan_bencana)
        ON UPDATE CASCADE ON DELETE CASCADE
);
CREATE TABLE foto_pengumuman (
    id_foto INT NOT NULL,
    id_pengumuman INT NOT NULL,
    PRIMARY KEY (id_foto, id_pengumuman),
    CONSTRAINT fk_fp_foto
        FOREIGN KEY (id_foto) REFERENCES foto(id_foto)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_fp_pengumuman
        FOREIGN KEY (id_pengumuman) REFERENCES pengumuman(id_pengumuman)
        ON UPDATE CASCADE ON DELETE CASCADE
);

INSERT INTO foto (foto) VALUES
    ('/uploads/laporan/banjir_cibunar_01.jpg'),
    ('/uploads/laporan/banjir_cibunar_02.jpg'),
    ('/uploads/laporan/mbg_cianjur_01.jpg'),
    ('/uploads/laporan/erupsi_lewotobi_01.jpg'),
    ('/uploads/penanganan/evakuasi_banjir_bogor_01.jpg'),
    ('/uploads/penanganan/medis_mbg_cianjur_01.jpg'),
    ('/uploads/penanganan/evakuasi_lewotobi_01.jpg'),
    ('/uploads/pengumuman/infografis_banjir_jabodetabek_01.jpg'),
    ('/uploads/pengumuman/status_awas_lewotobi_01.jgp');

INSERT INTO foto_laporan_bencana (id_foto, id_laporan_bencana) VALUES
    (1, 1),
    (2, 1),
    (3, 2),
    (4, 10);

INSERT INTO foto_penanganan_bencana (id_foto, id_laporan_penanganan_bencana) VALUES
    (5, 1),
    (6, 2),
    (7, 6);

INSERT INTO foto_pengumuman (id_foto, id_pengumuman) VALUES
    (8, 1),
    (9, 2);
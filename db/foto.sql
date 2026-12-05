DROP TABLE IF EXISTS foto_penanganan_bencana;
DROP TABLE IF EXISTS foto_laporan_bencana;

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
    ('https://storage.simurban.go.id/laporan/semeru_supiturang_01.jpg'),
    ('https://storage.simurban.go.id/laporan/semeru_supiturang_02.jpg'),
    ('https://storage.simurban.go.id/laporan/mbg_gegerkalong_01.jpg'),
    ('https://storage.simurban.go.id/laporan/rob_bitung_01.jpg'),
    ('https://storage.simurban.go.id/penanganan/evakuasi_semeru_01.jpg'),
    ('https://storage.simurban.go.id/penanganan/medis_gegerkalong_01.jpg'),
    ('https://storage.simurban.go.id/penanganan/pompa_bitung_01.jpg'),
    ('https://storage.simurban.go.id/pengumuman/infografis_cuaca_01.png'),
    ('https://storage.simurban.go.id/pengumuman/peta_posko_02.png');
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

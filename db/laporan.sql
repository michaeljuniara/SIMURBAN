DROP TABLE IF EXISTS laporan_penanganan_bencana;
DROP TABLE IF EXISTS laporan_bencana;
DROP TABLE IF EXISTS pengumuman;
DROP TYPE IF EXISTS tipe_bencana_enum;
DROP TYPE IF EXISTS status_laporan_enum;
DROP TYPE IF EXISTS status_pengumuman_enum;

CREATE TYPE status_pengumuman_enum AS ENUM ('aktif', 'arsip');
CREATE TYPE tipe_bencana_enum AS ENUM (
    'gunung_meletus',
    'keracunan_mbg',
    'banjir',
    'kebakaran_hutan'
);
CREATE TYPE status_laporan_enum AS ENUM (
    'dikirim',
    'terverifikasi',
    'ditolak',
    'ditutup'
);
CREATE TABLE laporan_bencana (
    id_laporan_bencana SERIAL PRIMARY KEY,
    tanggal DATE NOT NULL DEFAULT CURRENT_DATE,
    waktu TIME NOT NULL DEFAULT CURRENT_TIME,
    tipe tipe_bencana_enum NOT NULL,
    deskripsi TEXT NOT NULL,
    status_laporan status_laporan_enum NOT NULL DEFAULT 'dikirim',
    catatan_penolakan TEXT,
    nik CHAR(16) NOT NULL,
    id_desa CHAR(13) NOT NULL,
    id_petugas INT REFERENCES petugas(id_petugas) DEFAULT NULL,
    CONSTRAINT fk_laporan_warga
        FOREIGN KEY (nik) REFERENCES warga(nik)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_laporan_desa
        FOREIGN KEY (id_desa) REFERENCES desa(id_desa)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_laporan_petugas
        FOREIGN KEY (id_petugas) REFERENCES petugas(id_petugas)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_catatan_penolakan
        CHECK (status_laporan <> 'ditolak' OR (catatan_penolakan IS NOT NULL AND LENGTH(TRIM(catatan_penolakan)) > 0))
);
CREATE TABLE laporan_penanganan_bencana (
    id_laporan_penanganan_bencana SERIAL PRIMARY KEY,
    id_laporan_bencana INT NOT NULL UNIQUE,
    id_petugas INT NOT NULL,
    tanggal DATE NOT NULL DEFAULT CURRENT_DATE,
    deskripsi TEXT NOT NULL,
    korban_luka INT NOT NULL DEFAULT 0 CHECK (korban_luka >= 0),
    korban_meninggal INT NOT NULL DEFAULT 0 CHECK (korban_meninggal >= 0),
    korban_hilang INT NOT NULL DEFAULT 0 CHECK (korban_hilang >= 0),
    CONSTRAINT fk_penanganan_laporan
        FOREIGN KEY (id_laporan_bencana) REFERENCES laporan_bencana(id_laporan_bencana)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_penanganan_petugas
        FOREIGN KEY (id_petugas) REFERENCES petugas(id_petugas)
        ON UPDATE CASCADE ON DELETE RESTRICT
);
CREATE TABLE pengumuman (
    id_pengumuman SERIAL PRIMARY KEY,
    judul VARCHAR(255) NOT NULL,
    tanggal DATE NOT NULL DEFAULT CURRENT_DATE,
    deskripsi TEXT NOT NULL,
    status_pengumuman status_pengumuman_enum NOT NULL DEFAULT 'aktif',
    id_petugas INT NOT NULL,
    CONSTRAINT fk_pengumuman_petugas
        FOREIGN KEY (id_petugas) REFERENCES petugas(id_petugas)
        ON UPDATE CASCADE ON DELETE RESTRICT
);
CREATE UNIQUE INDEX uq_laporan_aktif_desa_tipe
    ON laporan_bencana (id_desa, tipe)
    WHERE status_laporan IN ('dikirim', 'terverifikasi');
    
INSERT INTO laporan_bencana (
    tanggal, waktu, tipe, deskripsi, status_laporan,
    catatan_penolakan, nik, id_desa, id_petugas) VALUES
    
    ('2026-12-10', '17:00:00', 'banjir',
    'Luapan Kali Cibunar memicu banjir yang merendam permukiman warga di Desa Cibunar, Kecamatan Parung Panjang.',
    'ditutup', NULL, '2450262838189853', '32.01.20.2008', 1),

    ('2025-04-21', '12:30:00', 'keracunan_mbg',
    'Puluhan siswa MAN 1 Cianjur dan SMP PGRI 1 Cianjur mengalami mual, muntah, dan pusing setelah menyantap paket Makan Bergizi Gratis (MBG).',
    'terverifikasi', NULL, '9285302286657158', '32.03.01.1010', 2),

    ('2025-04-29', '14:15:00', 'keracunan_mbg',
    'Sejumlah siswa SMPN 35 Bandung di wilayah Coblong mengeluhkan mual dan diare usai mengonsumsi paket MBG di sekolah.',
    'ditolak',
    'Laporan duplikat; kejadian keracunan pangan di Kecamatan Coblong sudah tercatat dalam laporan resmi Dinas Kesehatan Kota Bandung.',
    '3852790343881925', '32.73.02.1004', 3),

    ('2023-12-03', '14:54:00', 'gunung_meletus',
    'Gunung Marapi mengalami erupsi eksplosif dengan kolom abu vulkanik setinggi 3.000 meter dan hujan abu di Kecamatan Sungai Pua.',
    'ditolak',
    'Laporan duplikat dengan rilis darurat resmi Pos Pengamatan Gunung Api (PGA) Marapi dan BPBD Kabupaten Agam.',
    '5924868649012157', '13.06.12.2004', 4),

    ('2023-03-11', '12:12:00', 'gunung_meletus',
    'Gunung Merapi meluncurkan awan panas guguran (APG) ke arah Kali Bebeng dan Kali Krasak disertai hujan abu vulkanik di wilayah lereng.',
    'dikirim', NULL, '0425151161520886', '34.04.17.2003', NULL),

    ('2025-01-16', '10:30:00', 'keracunan_mbg',
    'Sebanyak 40 siswa SDN Dukuh 03 Sukoharjo mengalami mual, pusing, dan muntah usai mengonsumsi menu ayam krispi dari paket MBG.',
    'terverifikasi', NULL, '9955147143067216', '33.11.04.1011', 6),

    ('2025-03-04', '06:00:00', 'banjir',
    'Luapan Kali Bekasi akibat hujan deras di wilayah hulu merendam permukiman warga dan jalan utama di Bekasi Timur hingga ketinggian 2 sampai 3 meter.',
    'dikirim', NULL, '5866875416870827', '32.75.01.1002', NULL),

    ('2023-09-06', '11:30:00', 'kebakaran_hutan',
    'Kebakaran hutan dan lahan melanda padang savana Bukit Teletubbies di kawasan Taman Nasional Bromo Tengger Semeru akibat percikan flare.',
    'ditutup', NULL, '4821439564228418', '35.13.01.2001', 8),

    ('2025-01-13', '11:00:00', 'keracunan_mbg',
    'Puluhan siswa SDN 003 Nunukan Selatan mengalami mual dan diare setelah menyantap paket Makan Bergizi Gratis (MBG).',
    'ditutup', NULL, '4703054999835732', '65.03.09.1002', 9),

    ('2024-11-03', '23:57:00', 'gunung_meletus',
    'Erupsi eksplosif Gunung Lewotobi Laki-Laki melontarkan batu pijar dan material vulkanik panas ke permukiman warga di Desa Klatanlo dan sekitarnya.',
    'terverifikasi', NULL, '2254561965602113', '53.06.01.2021', 5);

INSERT INTO laporan_penanganan_bencana (id_laporan_bencana, id_petugas, tanggal, deskripsi, korban_luka, korban_meninggal, korban_hilang) VALUES
    (1, 1, '2026-12-11', 'Badan Penanggulangan Bencana Daerah (BPBD) Kabupaten Bogor melaporkan wilayah terdampak banjir berada di Desa Cibunar (152 jiwa) dan Desa Lumpang (1.178 jiwa), Kecamatan Parung Panjang, dengan total 1.330 jiwa terdampak.', 0, 0, 0),
    (2, 2, '2025-04-22', 'Pemkab Cianjur menetapkan status Kejadian Luar Biasa (KLB) keracunan pangan; Dinas Kesehatan mengevakuasi 78 siswa ke RSUD Sayang, RS Bhayangkara, dan puskesmas setempat serta mengamankan sampel makanan.', 78, 0, 0),
    (6, 6, '2025-01-16', 'Tim medis Puskesmas Sukoharjo dan Dinas Kesehatan Kabupaten Sukoharjo menangani 40 siswa terdampak hingga seluruhnya pulih serta menarik sisa paket menu untuk pemeriksaan laboratorium.', 40, 0, 0),
    (8, 8, '2023-09-14', 'Tim gabungan TNBTS, BPBD Kabupaten Probolinggo, TNI-Polri, dan BNPB memadamkan api melalui operasi darat dan water bombing setelah membakar sekitar 504 hektare savana tanpa korban jiwa.', 0, 0, 0),
    (9, 9, '2025-01-14', 'Puskesmas Nunukan Selatan bersama Dinas Kesehatan Kabupaten Nunukan menangani 29 siswa terdampak dan menghentikan sementara distribusi dari dapur penyedia terkait untuk evaluasi higienitas.', 29, 0, 0),
    (10, 5, '2024-11-05', 'BNPB, Basarnas, TNI-Polri, dan BPBD Flores Timur mengevakuasi ribuan warga ke posko pengungsian serta menangani korban luka dan meninggal dunia akibat lontaran material vulkanik di Kecamatan Wulanggitang.', 63, 9, 0);

INSERT INTO pengumuman (judul, tanggal, deskripsi, status_pengumuman, id_petugas) VALUES
    ('Peringatan Dini Cuaca Ekstrem & Potensi Banjir Jabodetabek', '2025-03-03',
    'BMKG dan BPBD mengimbau warga di bantaran Kali Bekasi, Ciliwung, dan wilayah rawan genangan untuk mewaspadai hujan berintensitas lebat serta menyiapkan evakuasi mandiri.',
    'aktif', 2),
    ('Penetapan Status Awas (Level IV) Gunung Lewotobi Laki-Laki', '2024-11-04',
    'PVMBG Badan Geologi merekomendasikan masyarakat dan wisatawan tidak beraktivitas dalam radius 7 km dari pusat erupsi Gunung Lewotobi Laki-Laki serta mewaspadai potensi banjir lahar hujan.',
    'aktif', 6),
    ('Penutupan Sementara Kawasan Wisata Bromo Akibat Karhutla Savana', '2023-09-07',
    'Balai Besar Taman Nasional Bromo Tengger Semeru (TNBTS) menutup sementara seluruh akses wisata Gunung Bromo demi kelancaran pemadaman kebakaran di area Bukit Teletubbies.',
    'arsip', 1),
    ('Pengawasan Keamanan Pangan & Pelaporan Cepat Program MBG', '2025-04-22',
    'Dinas Kesehatan meminta pihak sekolah dan penyedia dapur MBG memperketat standar higienitas pengolahan makanan serta segera melapor ke puskesmas terdekat jika siswa mengalami gejala mual atau muntah.',
    'aktif', 8);
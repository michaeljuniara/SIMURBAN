DROP TABLE IF EXISTS laporan_penanganan_bencana;
DROP TABLE IF EXISTS laporan_bencana;
DROP TABLE IF EXISTS pengumuman;
DROP TYPE IF EXISTS tingkat_keparahan_enum;
DROP TYPE IF EXISTS tipe_bencana_enum;
DROP TYPE IF EXISTS status_laporan_enum;
DROP TYPE IF EXISTS status_pengumuman_enum;

CREATE TYPE status_pengumuman_enum AS ENUM ('aktif', 'arsip');
CREATE TYPE tingkat_keparahan_enum AS ENUM ('ringan', 'sedang', 'berat');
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
    judul VARCHAR(255) NOT NULL,
    tanggal DATE NOT NULL DEFAULT CURRENT_DATE,
    waktu TIME NOT NULL DEFAULT CURRENT_TIME,
    tipe tipe_bencana_enum NOT NULL,
    deskripsi TEXT NOT NULL,
    tingkat_keparahan tingkat_keparahan_enum NOT NULL,
    status_laporan status_laporan_enum NOT NULL DEFAULT 'dikirim',
    catatan_penolakan TEXT,
    nik CHAR(16),
    id_desa CHAR(13),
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
    id_laporan_bencana INT NOT NULL,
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
    id_petugas INT NOT NULL REFERENCES petugas(id_petugas),
    CONSTRAINT fk_pengumuman_petugas
        FOREIGN KEY (id_petugas) REFERENCES petugas(id_petugas)
        ON UPDATE CASCADE ON DELETE RESTRICT
);
CREATE UNIQUE INDEX uq_laporan_aktif_kelurahan_tipe
    ON laporan_bencana (kelurahan_id, tipe)
    WHERE status IN ('dikirim', 'terverifikasi');
    
INSERT INTO laporan_bencana (
    judul, tanggal, waktu, tipe, deskripsi, tingkat_keparahan, status_laporan,
    catatan_penolakan, nik, id_desa, id_petugas) VALUES
    -- ID 1: Ditutup (Sudah ada penanganan #1)
    ('Erupsi Gunung Semeru & Hujan Abu Supiturang', '2026-04-08', '08:47:00', 'gunung_meletus',
    'Erupsi Gunung Semeru disertai hujan abu vulkanik tebal di lereng selatan.',
    'berat', 'ditutup', NULL, '2450262838189853', '35.08.12.2012', 1),

    -- ID 2: Terverifikasi (Sudah ada penanganan #2)
    ('Dugaan Keracunan MBG SDN Gegerkalong', '2026-06-13', '18:45:00', 'keracunan_mbg',
    'Puluhan siswa SD mengalami mual dan pusing setelah menyantap paket makan bergizi gratis.',
    'berat', 'terverifikasi', NULL, '9285302286657158', '32.73.01.1002', 2),

    -- ID 3: Ditolak (Dengan catatan penolakan petugas)
    ('Laporan Dugaan Keracunan Penggilingan', '2026-11-20', '23:28:00', 'keracunan_mbg',
    'Laporan dugaan keracunan makanan siang sekolah, namun hasil uji laboratorium negatif.',
    'berat', 'ditolak',
    'Hasil uji laboratorium sampel makanan negatif dan tidak ditemukan indikasi keracunan pangan.',
    '3852790343881925', '31.75.06.1005', 3),

    -- ID 4: Ditolak (Dengan catatan penolakan petugas)
    ('Peningkatan Aktivitas Vulkanik Marapi', '2026-11-18', '13:25:00', 'gunung_meletus',
    'Peningkatan aktivitas vulkanik Gunung Marapi dengan lontaran abu ringan.',
    'sedang', 'ditolak',
    'Laporan duplikat dengan rilis resmi pos pengamatan gunung api setempat.',
    '5924868649012157', '13.06.07.2003', 4),

    -- ID 5: Dikirim (Belum diverifikasi petugas)
    ('Awan Panas Guguran Gunung Merapi', '2026-02-22', '12:06:00', 'gunung_meletus',
    'Aktivitas vulkanik Gunung Merapi mengeluarkan awan panas guguran sejauh 2 km.',
    'sedang', 'dikirim', NULL, '0425151161520886', '34.04.16.2005', NULL),

    -- ID 6: Terverifikasi (Sudah ada penanganan #3)
    ('Keracunan Massal Menu Siang SMP Sumampir', '2026-01-28', '18:52:00', 'keracunan_mbg',
    'Siswa SMP mengalami gejala muntah massal pasca pembagian menu siang.',
    'sedang', 'terverifikasi', NULL, '9955147143067216', '33.02.24.1004', 6),

    -- ID 7: Dikirim (Belum diverifikasi petugas)
    ('Luapan Sungai Citarum Margamukti', '2026-03-23', '23:25:00', 'banjir',
    'Luapan Sungai Citarum merendam ratusan rumah warga dengan ketinggian air 1,5 meter.',
    'berat', 'dikirim', NULL, '5866875416870827', '32.04.05.2002', NULL),

    -- ID 8: Ditutup (Sudah ada penanganan #4)
    ('Kebakaran Lahan Gambut Bukit Tunggal', '2026-08-06', '20:51:00', 'kebakaran_hutan',
    'Titik api terdeteksi di lahan gambut kering seluas 3 hektar.',
    'ringan', 'ditutup', NULL, '4821439564228418', '62.71.03.1003', 8),

    -- ID 9: Ditutup (Sudah ada penanganan #5)
    ('Keracunan Susu Kemasan Pelajar Karampuang', '2026-05-04', '03:19:00', 'keracunan_mbg',
    'Beberapa siswa dilarikan ke puskesmas akibat sakit perut usai konsumsi susu kemasan.',
    'berat', 'ditutup', NULL, '4703054999835732', '73.71.10.1005', 9),

    -- ID 10: Terverifikasi (Sudah ada penanganan #6)
    ('Banjir Rob Pesisir Winenet Satu', '2026-11-23', '22:47:00', 'banjir',
    'Banjir rob disertai hujan lebat menggenangi permukiman pesisir.',
    'ringan', 'terverifikasi', NULL, '2254561965602113', '71.72.04.1003', 5);

INSERT INTO laporan_penanganan_bencana (id_laporan_bencana, id_petugas, tanggal, deskripsi, korban_luka, korban_meninggal, korban_hilang ) VALUES
    (1, 1, '2026-04-09', 'BPBD Lumajang mengevakuasi 320 warga ke posko pengungsian dan membersihkan material abu vulkanik.', 4, 0, 0),
    (2, 2, '2026-06-13', 'Dinas Kesehatan Kota Bandung mengevakuasi seluruh siswa terdampak ke RSUD dan mengamankan sampel pangan.', 28, 0, 0),
    (6, 6, '2026-01-28', 'Tim medis Puskesmas Purwokerto Utara telah menangani seluruh siswa di ruang UGD dan kondisi berangsur pulih.', 15, 0, 0),
    (8, 8, '2026-08-07', 'Manggala Agni bersama Damkar Palangka Raya berhasil memadamkan seluruh titik api lahan gambut.', 0, 0, 0),
    (9, 9, '2026-05-04', 'Seluruh siswa telah mendapatkan penanganan medis dan distribusi batch produk susu kemasan terkait dihentikan.', 11, 0, 0),
    (10, 5, '2026-11-24', 'Petugas BPBD Kota Bitung menyiagakan pompa penyedot air mobile dan mendistribusikan logistik darurat.', 0, 0, 0);

INSERT INTO pengumuman (judul, tanggal, deskripsi, status_pengumuman, id_petugas) VALUES
    ('Peringatan Dini Cuaca Ekstrem & Potensi Banjir', '2026-11-20',
    'Masyarakat di wilayah bantaran sungai dan pesisir diimbau meningkatkan kewaspadaan terhadap potensi hujan lebat.',
    'aktif', 2),
    ('Layanan Posko Kesehatan & Ambulans Siaga 24 Jam', '2026-11-22',
    'Posko kesehatan darurat dibuka di kantor kelurahan dan kecamatan setempat untuk layanan pemeriksaan warga terdampak.',
    'aktif', 6),
    ('Himbauan Penggunaan Masker Wilayah Rawan Abu Vulkanik', '2026-04-10',
    'Warga di radius terdampak hujan abu diimbau menggunakan masker N95 saat beraktivitas di luar ruangan.',
    'arsip', 1),
    ('Larangan Pembukaan Lahan dengan Cara Membakar', '2026-08-08',
    'Masyarakat diingatkan untuk tidak melakukan pembakaran lahan kering selama musim kemarau.',
    'aktif', 8);
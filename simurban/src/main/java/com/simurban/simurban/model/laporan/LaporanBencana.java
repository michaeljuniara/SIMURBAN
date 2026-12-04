package com.simurban.simurban.model.laporan;

import jakarta.persistence.*;

import java.sql.Date;
import java.sql.Time;

import com.simurban.simurban.model.enums.StatusLaporan;
import com.simurban.simurban.model.enums.TingkatKeparahanBencana;
import com.simurban.simurban.model.enums.TipeBencana;
import com.simurban.simurban.model.orang.Petugas;
import com.simurban.simurban.model.orang.Warga;
import com.simurban.simurban.model.wilayah.Desa;

@Entity
@Table(name = "laporan_bencana")
public class LaporanBencana {
    @Id
    private String id_laporan_bencana;

    @Column(length = 255, nullable = false)
    private String judul;

    private Date tanggal;

    private Time waktu;

    @Enumerated(EnumType.STRING)
    private TipeBencana tipe;

    @Column(nullable = false)
    private String deskripsi;

    @Enumerated(EnumType.STRING)
    private TingkatKeparahanBencana tingkat_keparahan;

    @Enumerated(EnumType.STRING)
    private StatusLaporan status_laporan;

    @Column(nullable = false)
    private String catatan_penolakan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nik", nullable = false) // Otomatis merujuk ke @Id (nik) di Warga
    private Warga nik;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_desa", nullable = false) // Otomatis merujuk ke @Id (id_desa) di Desa
    private Desa id_desa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_petugas") // Otomatis merujuk ke @Id (id_petugas) di Petugas
    private Petugas id_petugas;

    public String getId_laporan_bencana() {
        return id_laporan_bencana;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public Date getTanggal() {
        return tanggal;
    }

    public void setTanggal(Date tanggal) {
        this.tanggal = tanggal;
    }

    public Time getWaktu() {
        return waktu;
    }

    public void setWaktu(Time waktu) {
        this.waktu = waktu;
    }

    public TipeBencana getTipe() {
        return tipe;
    }

    public void setTipe(TipeBencana tipe) {
        this.tipe = tipe;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public TingkatKeparahanBencana getTingkat_keparahan() {
        return tingkat_keparahan;
    }

    public void setTingkat_keparahan(TingkatKeparahanBencana tingkat_keparahan) {
        this.tingkat_keparahan = tingkat_keparahan;
    }

    public StatusLaporan getStatus_laporan() {
        return status_laporan;
    }

    public void setStatus_laporan(StatusLaporan status_laporan) {
        this.status_laporan = status_laporan;
    }

    public String getCatatan_penolakan() {
        return catatan_penolakan;
    }

    public void setCatatan_penolakan(String catatan_penolakan) {
        this.catatan_penolakan = catatan_penolakan;
    }

    public Warga getNik() {
        return nik;
    }

    public void setNik(Warga nik) {
        this.nik = nik;
    }

    public Desa getId_desa() {
        return id_desa;
    }

    public void setId_desa(Desa id_desa) {
        this.id_desa = id_desa;
    }

    public Petugas getId_petugas() {
        return id_petugas;
    }

    public void setId_petugas(Petugas id_petugas) {
        this.id_petugas = id_petugas;
    }
}

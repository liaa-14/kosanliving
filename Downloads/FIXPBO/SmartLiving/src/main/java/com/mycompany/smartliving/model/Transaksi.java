package com.mycompany.smartliving.model;

import java.time.LocalDate;

/**
 * Kelas induk untuk semua jenis transaksi pembayaran kost.
 */
public abstract class Transaksi {
    private final String idTransaksi;
    private String tanggal;
    private final int nominal;
    private final Kamar kamar;
    private String pesan;

    /**
     * Membuat transaksi baru dengan tanggal hari ini.
     *
     * @param idTransaksi id transaksi, contoh "TRX-1"
     * @param nominal jumlah uang yang dibayar
     * @param kamar kamar yang dibayar
     */
    public Transaksi(String idTransaksi, int nominal, Kamar kamar) {
        this.idTransaksi = idTransaksi;
        this.nominal = nominal;
        this.kamar = kamar;
        this.tanggal = LocalDate.now().toString();
        this.pesan = "";
    }

    /**
     * @return id transaksi
     */
    public String getIdTransaksi() {
        return idTransaksi;
    }

    /**
     * @return tanggal transaksi (format yyyy-MM-dd)
     */
    public String getTanggal() {
        return tanggal;
    }

    /**
     * @param tanggal tanggal transaksi (format yyyy-MM-dd), dipakai saat baca data dari CSV
     */
    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }

    /**
     * @return jumlah uang yang dibayar
     */
    public int getNominal() {
        return nominal;
    }

    /**
     * @return kamar yang dibayar
     */
    public Kamar getKamar() {
        return kamar;
    }

    /**
     * Alasan gagal kalau {@link #prosesTransaksi()} mengembalikan false.
     *
     * @return pesan kegagalan terakhir
     */
    public String getPesan() {
        return pesan;
    }

    /**
     * @param pesan pesan kegagalan yang disimpan
     */
    protected void setPesan(String pesan) {
        this.pesan = pesan;
    }

    // dipakai bareng oleh PembayaranAwal dan Pelunasan supaya tidak ditulis dua kali
    /**
     * Mengecek nominal lebih dari 0. Kalau tidak, pesan kegagalan langsung diisi.
     *
     * @return true kalau nominal valid
     */
    protected boolean nominalPositif() {
        if (nominal <= 0) {
            setPesan("Nominal pembayaran harus lebih dari 0.");
            return false;
        }
        return true;
    }

    /**
     * @return nama jenis transaksi, contoh "Pelunasan"
     */
    public abstract String getJenis();

    /**
     * Memproses transaksi dan mengubah data kamar kalau berhasil.
     *
     * @return true kalau transaksi berhasil diproses
     */
    public abstract boolean prosesTransaksi();
}

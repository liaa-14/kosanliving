package com.mycompany.smartliving.model;

/**
 * Satu kamar kost beserta harga, status, penghuni, dan sisa tagihannya.
 */
public class Kamar {
    private final String nomor;
    private final int harga;
    private boolean terisi;
    private int sisaTagihan;
    private Penghuni penghuni;

    /**
     * Membuat kamar baru yang masih kosong.
     *
     * @param nomor nomor kamar, contoh "101"
     * @param harga harga sewa kamar (rupiah)
     */
    public Kamar(String nomor, int harga) {
        this.nomor = nomor;
        this.harga = harga;
        this.terisi = false;
        this.sisaTagihan = 0;
        this.penghuni = null;
    }

    /**
     * @return nomor kamar
     */
    public String getNomor() {
        return nomor;
    }

    /**
     * @return harga sewa kamar
     */
    public int getHarga() {
        return harga;
    }

    /**
     * @return true kalau kamar sudah ada penghuninya
     */
    public boolean isTerisi() {
        return terisi;
    }

    /**
     * @param terisi status baru kamar (true = terisi)
     */
    public void setTerisi(boolean terisi) {
        this.terisi = terisi;
    }

    /**
     * @return sisa tagihan yang belum dibayar
     */
    public int getSisaTagihan() {
        return sisaTagihan;
    }

    /**
     * Mengubah sisa tagihan. Nilai negatif diabaikan.
     *
     * @param sisaTagihan sisa tagihan baru (harus 0 atau lebih)
     */
    public void setSisaTagihan(int sisaTagihan) {
        if (sisaTagihan >= 0) {
            this.sisaTagihan = sisaTagihan;
        }
    }

    /**
     * @return penghuni kamar, atau null kalau kamar kosong
     */
    public Penghuni getPenghuni() {
        return penghuni;
    }

    /**
     * @param penghuni penghuni baru kamar ini
     */
    public void setPenghuni(Penghuni penghuni) {
        this.penghuni = penghuni;
    }

    /**
     * @return "Full" kalau terisi, "Kosong" kalau belum
     */
    public String getStatus() {
        return terisi ? "Full" : "Kosong";
    }

    /**
     * @return nama penghuni, atau "-" kalau kamar kosong
     */
    public String getNamaPenghuni() {
        return penghuni == null ? "-" : penghuni.getNama();
    }
}

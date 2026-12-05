package com.mycompany.smartliving.model;

/**
 * Transaksi pembayaran pertama saat penghuni baru masuk ke kamar.
 */
public class PembayaranAwal extends Transaksi {
    /** Nama jenis transaksi ini (juga dipakai di file CSV). */
    public static final String JENIS = "Pembayaran Awal";

    private final Penghuni penghuni;

    /**
     * Membuat transaksi pembayaran awal.
     *
     * @param idTransaksi id transaksi
     * @param nominal jumlah yang dibayar
     * @param kamar kamar yang disewa
     * @param penghuni penghuni baru kamar tersebut
     */
    public PembayaranAwal(String idTransaksi, int nominal, Kamar kamar, Penghuni penghuni) {
        super(idTransaksi, nominal, kamar);
        this.penghuni = penghuni;
    }

    @Override
    public String getJenis() {
        return JENIS;
    }

    /**
     * Mengisi kamar dengan penghuni dan menghitung sisa tagihan.
     * Gagal kalau kamar sudah terisi, nominal 0 atau kurang, atau nominal melebihi harga sewa.
     *
     * @return true kalau berhasil
     */
    @Override
    public boolean prosesTransaksi() {
        Kamar kamar = getKamar();

        if (kamar.isTerisi()) {
            setPesan("Kamar " + kamar.getNomor() + " sudah terisi.");
            return false;
        }
        if (!nominalPositif()) {
            return false;
        }
        if (getNominal() > kamar.getHarga()) {
            setPesan("Nominal melebihi harga sewa kamar.");
            return false;
        }

        kamar.setPenghuni(penghuni);
        kamar.setTerisi(true);
        kamar.setSisaTagihan(kamar.getHarga() - getNominal());
        return true;
    }
}

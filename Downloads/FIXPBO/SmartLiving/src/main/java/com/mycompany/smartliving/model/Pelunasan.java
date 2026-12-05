package com.mycompany.smartliving.model;

/**
 * Transaksi pembayaran untuk melunasi sisa tagihan kamar.
 */
public class Pelunasan extends Transaksi {
    /** Nama jenis transaksi ini (juga dipakai di file CSV). */
    public static final String JENIS = "Pelunasan";

    /**
     * Membuat transaksi pelunasan.
     *
     * @param idTransaksi id transaksi
     * @param nominal jumlah yang dibayar
     * @param kamar kamar yang dilunasi
     */
    public Pelunasan(String idTransaksi, int nominal, Kamar kamar) {
        super(idTransaksi, nominal, kamar);
    }

    @Override
    public String getJenis() {
        return JENIS;
    }

    /**
     * Mengurangi sisa tagihan kamar sebesar nominal.
     * Gagal kalau kamar kosong, sudah lunas, nominal 0 atau kurang, atau nominal melebihi sisa tagihan.
     *
     * @return true kalau berhasil
     */
    @Override
    public boolean prosesTransaksi() {
        Kamar kamar = getKamar();

        if (!kamar.isTerisi()) {
            setPesan("Kamar " + kamar.getNomor() + " belum ada penghuninya.");
            return false;
        }
        if (kamar.getSisaTagihan() == 0) {
            setPesan("Kamar " + kamar.getNomor() + " sudah lunas, tidak ada tagihan.");
            return false;
        }
        if (!nominalPositif()) {
            return false;
        }
        if (getNominal() > kamar.getSisaTagihan()) {
            setPesan("Nominal melebihi sisa tagihan.");
            return false;
        }

        kamar.setSisaTagihan(kamar.getSisaTagihan() - getNominal());
        return true;
    }
}

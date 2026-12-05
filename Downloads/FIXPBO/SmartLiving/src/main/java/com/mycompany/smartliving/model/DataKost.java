package com.mycompany.smartliving.model;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Mengelola data kamar dan transaksi kost (bagian Model).
 * Penyimpanan ke CSV dikerjakan oleh {@link PenyimpananCsv}.
 */
public class DataKost {

    private static final String FILE_KAMAR = "data/kamar.csv";
    private static final String FILE_TRANSAKSI = "data/transaksi.csv";
    private static final String AWALAN_ID = "TRX-";

    // data kamar awal, urutannya saling berpasangan (nomor ke-i dengan harga ke-i)
    private static final String[] NOMOR_AWAL = {"101", "102", "103", "104", "105"};
    private static final int[] HARGA_AWAL = {800000, 800000, 850000, 900000, 950000};

    private final ArrayList<Kamar> daftarKamar;
    private final ArrayList<Transaksi> riwayat;
    private final PenyimpananCsv penyimpanan;
    private String pesanTerakhir = "";

    /**
     * Membuat DataKost dengan file CSV bawaan (folder data/).
     */
    public DataKost() {
        this(FILE_KAMAR, FILE_TRANSAKSI);
    }

    /**
     * Membuat DataKost dengan file CSV tertentu. Data langsung dibaca saat objek dibuat.
     *
     * @param fileKamar lokasi file CSV kamar
     * @param fileTransaksi lokasi file CSV transaksi
     */
    public DataKost(String fileKamar, String fileTransaksi) {
        penyimpanan = new PenyimpananCsv(fileKamar, fileTransaksi);
        daftarKamar = penyimpanan.bacaKamar();
        riwayat = penyimpanan.bacaTransaksi(daftarKamar);
    }

    /**
     * @return semua kamar
     */
    public ArrayList<Kamar> getDaftarKamar() {
        return daftarKamar;
    }

    /**
     * @return semua transaksi yang pernah dilakukan
     */
    public ArrayList<Transaksi> getRiwayat() {
        return riwayat;
    }

    /**
     * @return pesan hasil operasi terakhir (berhasil atau alasan gagal)
     */
    public String getPesanTerakhir() {
        return pesanTerakhir;
    }

    /**
     * Mengubah 800000 menjadi Rp800.000.
     *
     * @param angka jumlah uang
     * @return teks dalam format rupiah
     */
    public static String rupiah(int angka) {
        String teks = String.format(Locale.US, "%,d", angka);
        return "Rp" + teks.replace(",", ".");
    }

    /**
     * Mencari kamar berdasarkan nomornya.
     *
     * @param nomor nomor kamar
     * @return kamar yang cocok, atau null kalau tidak ada
     */
    public Kamar cariKamar(String nomor) {
        for (Kamar k : daftarKamar) {
            if (k.getNomor().equals(nomor)) {
                return k;
            }
        }
        return null;
    }

    /**
     * Menambah kamar baru. Kamar yang nomornya sudah ada tidak ditambahkan lagi.
     *
     * @param kamar kamar yang mau ditambah
     */
    public void tambahKamar(Kamar kamar) {
        if (cariKamar(kamar.getNomor()) == null) {
            daftarKamar.add(kamar);
            penyimpanan.simpan(daftarKamar, riwayat);
        }
    }

    /**
     * Mengisi kamar bawaan (101 sampai 105) yang belum ada di data.
     */
    public void isiKamarAwal() {
        for (int i = 0; i < NOMOR_AWAL.length; i++) {
            tambahKamar(new Kamar(NOMOR_AWAL[i], HARGA_AWAL[i]));
        }
    }

    /**
     * Mencatat pembayaran awal penghuni baru. Hasilnya bisa dilihat lewat {@link #getPesanTerakhir()}.
     *
     * @param nomor nomor kamar
     * @param nama nama penghuni
     * @param hp nomor HP penghuni
     * @param bayar jumlah yang dibayar
     * @return true kalau berhasil, false kalau gagal
     */
    public boolean bayarAwal(String nomor, String nama, String hp, int bayar) {
        Kamar kamar = cariKamar(nomor);
        if (kamar == null) {
            return kamarTidakDitemukan(nomor);
        }
        if (kosong(nama) || kosong(hp)) {
            return gagal("Nama dan nomor HP wajib diisi.");
        }

        // koma diganti spasi supaya tidak merusak format CSV
        Penghuni penghuni = new Penghuni(nama.replace(",", " "), hp.replace(",", " "));
        Transaksi trx = new PembayaranAwal(buatIdTransaksi(), bayar, kamar, penghuni);
        return prosesDanCatat(trx, "Pembayaran awal kamar " + nomor + " berhasil.");
    }

    /**
     * Mencatat pembayaran untuk melunasi tagihan kamar.
     *
     * @param nomor nomor kamar
     * @param bayar jumlah yang dibayar
     * @return true kalau berhasil, false kalau gagal
     */
    public boolean lunasi(String nomor, int bayar) {
        Kamar kamar = cariKamar(nomor);
        if (kamar == null) {
            return kamarTidakDitemukan(nomor);
        }

        Transaksi trx = new Pelunasan(buatIdTransaksi(), bayar, kamar);
        return prosesDanCatat(trx, "Pembayaran kamar " + nomor + " berhasil.");
    }

    // proses transaksi, kalau berhasil masuk riwayat dan langsung disimpan ke CSV
    private boolean prosesDanCatat(Transaksi trx, String pesanBerhasil) {
        if (!trx.prosesTransaksi()) {
            return gagal(trx.getPesan());
        }

        riwayat.add(trx);
        penyimpanan.simpan(daftarKamar, riwayat);
        pesanTerakhir = pesanBerhasil + " Sisa tagihan: " + rupiah(trx.getKamar().getSisaTagihan());
        return true;
    }

    private String buatIdTransaksi() {
        return AWALAN_ID + (riwayat.size() + 1);
    }

    private boolean kamarTidakDitemukan(String nomor) {
        return gagal("Kamar " + nomor + " tidak ditemukan.");
    }

    private boolean gagal(String pesan) {
        pesanTerakhir = pesan;
        return false;
    }

    private boolean kosong(String teks) {
        return teks == null || teks.trim().isEmpty();
    }
}

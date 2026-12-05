package com.mycompany.smartliving.controller;

import com.mycompany.smartliving.model.DataKost;
import com.mycompany.smartliving.model.Kamar;
import com.mycompany.smartliving.model.Transaksi;
import java.util.ArrayList;

/**
 * Penghubung antara View (JavaFX) dan Model (DataKost).
 * Input dari form divalidasi di sini sebelum dikirim ke Model.
 */
public class KostController {

    /** Filter daftar kamar: tampilkan semua. */
    public static final String FILTER_SEMUA = "Semua";
    /** Filter daftar kamar: hanya yang kosong. */
    public static final String FILTER_KOSONG = "Kosong";
    /** Filter daftar kamar: hanya yang sudah terisi. */
    public static final String FILTER_FULL = "Full";

    private static final int HP_MIN_DIGIT = 8;
    private static final int HP_MAX_DIGIT = 15;
    private static final String HP_REGEX = "\\d{" + HP_MIN_DIGIT + "," + HP_MAX_DIGIT + "}";

    private final DataKost data;

    /**
     * Membuat controller dengan data dari file CSV bawaan.
     */
    public KostController() {
        this(new DataKost());
    }

    /**
     * Membuat controller dengan DataKost tertentu (dipakai juga untuk pengujian).
     *
     * @param data model yang dipakai controller ini
     */
    public KostController(DataKost data) {
        this.data = data;
    }

    /**
     * Mengisi kamar bawaan kalau belum ada di data.
     */
    public void siapkanDataAwal() {
        data.isiKamarAwal();
    }

    /**
     * Mengambil daftar kamar sesuai filter.
     *
     * @param filter {@link #FILTER_SEMUA}, {@link #FILTER_KOSONG}, atau {@link #FILTER_FULL}
     * @return kamar yang sesuai filter
     */
    public ArrayList<Kamar> ambilKamar(String filter) {
        ArrayList<Kamar> hasil = new ArrayList<>();
        for (Kamar k : data.getDaftarKamar()) {
            if (FILTER_KOSONG.equals(filter) && k.isTerisi()) {
                continue;
            }
            if (FILTER_FULL.equals(filter) && !k.isTerisi()) {
                continue;
            }
            hasil.add(k);
        }
        return hasil;
    }

    /**
     * @return semua transaksi yang pernah tercatat
     */
    public ArrayList<Transaksi> ambilRiwayat() {
        return data.getRiwayat();
    }

    /**
     * @return pesan hasil proses terakhir, untuk ditampilkan ke pengguna
     */
    public String getPesan() {
        return data.getPesanTerakhir();
    }

    /**
     * Memvalidasi isian form lalu mencatat pembayaran awal.
     *
     * @param nomor nomor kamar
     * @param nama nama penghuni
     * @param hp nomor HP (hanya angka, 8-15 digit)
     * @param bayarTeks jumlah bayar dalam bentuk teks
     * @return true kalau pembayaran tercatat, false kalau ditolak model (lihat {@link #getPesan()})
     * @throws IllegalArgumentException kalau ada kolom kosong, nomor HP tidak valid, atau jumlah bayar bukan angka
     */
    public boolean bayarAwal(String nomor, String nama, String hp, String bayarTeks) {
        nomor = bersihkan(nomor);
        nama = bersihkan(nama);
        hp = bersihkan(hp);
        bayarTeks = bersihkan(bayarTeks);

        if (nomor.isEmpty() || nama.isEmpty() || hp.isEmpty() || bayarTeks.isEmpty()) {
            throw new IllegalArgumentException("Semua kolom wajib diisi.");
        }
        if (!hp.matches(HP_REGEX)) {
            throw new IllegalArgumentException("Nomor HP hanya boleh berisi angka ("
                    + HP_MIN_DIGIT + "-" + HP_MAX_DIGIT + " digit).");
        }
        return data.bayarAwal(nomor, nama, hp, ubahKeAngka(bayarTeks));
    }

    /**
     * Memvalidasi isian form lalu mencatat pelunasan.
     *
     * @param nomor nomor kamar
     * @param bayarTeks jumlah bayar dalam bentuk teks
     * @return true kalau pembayaran tercatat, false kalau ditolak model (lihat {@link #getPesan()})
     * @throws IllegalArgumentException kalau ada kolom kosong atau jumlah bayar bukan angka
     */
    public boolean lunasi(String nomor, String bayarTeks) {
        nomor = bersihkan(nomor);
        bayarTeks = bersihkan(bayarTeks);

        if (nomor.isEmpty() || bayarTeks.isEmpty()) {
            throw new IllegalArgumentException("Semua kolom wajib diisi.");
        }
        return data.lunasi(nomor, ubahKeAngka(bayarTeks));
    }

    // null dianggap kosong supaya tidak NullPointerException
    private String bersihkan(String teks) {
        return teks == null ? "" : teks.trim();
    }

    private int ubahKeAngka(String teks) {
        try {
            return Integer.parseInt(teks);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Jumlah bayar harus berupa angka.");
        }
    }
}

package com.mycompany.smartliving.model;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

/**
 * Tugasnya cuma baca dan tulis file CSV kamar dan transaksi.
 * Aturan bisnis (bayar, lunas, dll) ada di {@link DataKost}.
 */
public class PenyimpananCsv {

    private static final String PEMISAH = ",";
    private static final String HEADER_KAMAR = "nomor,harga,terisi,sisaTagihan,namaPenghuni,noHp";
    private static final String HEADER_TRANSAKSI = "idTransaksi,tanggal,jenis,nomorKamar,nominal";

    // urutan kolom kamar.csv
    private static final int KAMAR_NOMOR = 0;
    private static final int KAMAR_HARGA = 1;
    private static final int KAMAR_TERISI = 2;
    private static final int KAMAR_SISA = 3;
    private static final int KAMAR_NAMA = 4;
    private static final int KAMAR_HP = 5;

    // urutan kolom transaksi.csv
    private static final int TRX_ID = 0;
    private static final int TRX_TANGGAL = 1;
    private static final int TRX_JENIS = 2;
    private static final int TRX_KAMAR = 3;
    private static final int TRX_NOMINAL = 4;

    private final String fileKamar;
    private final String fileTransaksi;

    /**
     * @param fileKamar lokasi file CSV data kamar
     * @param fileTransaksi lokasi file CSV riwayat transaksi
     */
    public PenyimpananCsv(String fileKamar, String fileTransaksi) {
        this.fileKamar = fileKamar;
        this.fileTransaksi = fileTransaksi;
    }

    // ================= BACA CSV =================

    /**
     * Membaca semua kamar dari file. Baris yang formatnya salah dilewati.
     *
     * @return daftar kamar (kosong kalau file belum ada)
     */
    public ArrayList<Kamar> bacaKamar() {
        ArrayList<Kamar> hasil = new ArrayList<>();
        File file = new File(fileKamar);
        if (!file.exists()) {
            return hasil;
        }
        try (Scanner baca = new Scanner(file)) {
            if (baca.hasNextLine()) {
                baca.nextLine(); // lewati baris judul (header)
            }
            while (baca.hasNextLine()) {
                String baris = baca.nextLine();
                if (baris.trim().isEmpty()) {
                    continue;
                }
                try {
                    hasil.add(ubahKeKamar(baris));
                } catch (RuntimeException e) {
                    System.out.println("Baris kamar dilewati (format salah): " + baris);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Gagal membaca " + fileKamar + ": " + e.getMessage());
        }
        return hasil;
    }

    /**
     * Membaca riwayat transaksi dari file. Transaksi untuk kamar yang tidak ada
     * di daftar kamar atau barisnya rusak akan dilewati.
     *
     * @param daftarKamar kamar yang sudah dibaca, dipakai untuk mencocokkan nomor kamar
     * @return daftar transaksi (kosong kalau file belum ada)
     */
    public ArrayList<Transaksi> bacaTransaksi(ArrayList<Kamar> daftarKamar) {
        ArrayList<Transaksi> hasil = new ArrayList<>();
        File file = new File(fileTransaksi);
        if (!file.exists()) {
            return hasil;
        }

        HashMap<String, Kamar> petaKamar = new HashMap<>();
        for (Kamar k : daftarKamar) {
            petaKamar.put(k.getNomor(), k);
        }

        try (Scanner baca = new Scanner(file)) {
            if (baca.hasNextLine()) {
                baca.nextLine(); // lewati header
            }
            while (baca.hasNextLine()) {
                String baris = baca.nextLine();
                if (baris.trim().isEmpty()) {
                    continue;
                }
                try {
                    Transaksi trx = ubahKeTransaksi(baris, petaKamar);
                    if (trx != null) {
                        hasil.add(trx);
                    }
                } catch (RuntimeException e) {
                    System.out.println("Baris transaksi dilewati (format salah): " + baris);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Gagal membaca " + fileTransaksi + ": " + e.getMessage());
        }
        return hasil;
    }

    // urutan: nomor, harga, terisi, sisaTagihan, nama, noHp
    private Kamar ubahKeKamar(String baris) {
        String[] data = baris.split(PEMISAH, -1);

        String nomor = data[KAMAR_NOMOR];
        if (!nomor.matches("\\d+")) {
            throw new IllegalArgumentException("Nomor kamar harus berupa angka: " + nomor);
        }

        Kamar k = new Kamar(nomor, Integer.parseInt(data[KAMAR_HARGA]));
        k.setTerisi(Boolean.parseBoolean(data[KAMAR_TERISI]));
        k.setSisaTagihan(Integer.parseInt(data[KAMAR_SISA]));
        if (k.isTerisi()) {
            k.setPenghuni(new Penghuni(data[KAMAR_NAMA], data[KAMAR_HP]));
        }
        return k;
    }

    // urutan: id, tanggal, jenis, nomorKamar, nominal
    // return null kalau kamarnya tidak ketemu
    private Transaksi ubahKeTransaksi(String baris, HashMap<String, Kamar> petaKamar) {
        String[] data = baris.split(PEMISAH, -1);

        Kamar kamar = petaKamar.get(data[TRX_KAMAR]);
        if (kamar == null) {
            return null;
        }
        int nominal = Integer.parseInt(data[TRX_NOMINAL]);

        Transaksi trx;
        if (data[TRX_JENIS].equals(PembayaranAwal.JENIS)) {
            trx = new PembayaranAwal(data[TRX_ID], nominal, kamar, kamar.getPenghuni());
        } else {
            trx = new Pelunasan(data[TRX_ID], nominal, kamar);
        }
        trx.setTanggal(data[TRX_TANGGAL]);
        return trx;
    }

    // ================= TULIS CSV =================

    /**
     * Menulis ulang kedua file CSV dengan data terbaru.
     *
     * @param daftarKamar semua kamar
     * @param riwayat semua transaksi
     */
    public void simpan(ArrayList<Kamar> daftarKamar, ArrayList<Transaksi> riwayat) {
        try {
            simpanKamar(daftarKamar);
            simpanTransaksi(riwayat);
        } catch (IOException e) {
            System.out.println("Gagal menyimpan data: " + e.getMessage());
        }
    }

    private void simpanKamar(ArrayList<Kamar> daftarKamar) throws IOException {
        buatFolder(fileKamar);
        try (PrintWriter tulis = new PrintWriter(new FileWriter(fileKamar))) {
            tulis.println(HEADER_KAMAR);
            for (Kamar k : daftarKamar) {
                String nama = "";
                String hp = "";
                if (k.isTerisi()) {
                    nama = k.getPenghuni().getNama();
                    hp = k.getPenghuni().getNoHp();
                }
                tulis.println(k.getNomor() + PEMISAH + k.getHarga() + PEMISAH + k.isTerisi() + PEMISAH
                        + k.getSisaTagihan() + PEMISAH + nama + PEMISAH + hp);
            }
        }
    }

    private void simpanTransaksi(ArrayList<Transaksi> riwayat) throws IOException {
        buatFolder(fileTransaksi);
        try (PrintWriter tulis = new PrintWriter(new FileWriter(fileTransaksi))) {
            tulis.println(HEADER_TRANSAKSI);
            for (Transaksi t : riwayat) {
                tulis.println(t.getIdTransaksi() + PEMISAH + t.getTanggal() + PEMISAH + t.getJenis() + PEMISAH
                        + t.getKamar().getNomor() + PEMISAH + t.getNominal());
            }
        }
    }

    // buat folder tujuan kalau belum ada
    private void buatFolder(String lokasiFile) {
        File folder = new File(lokasiFile).getParentFile();
        if (folder != null) {
            folder.mkdirs();
        }
    }
}

package com.mycompany.smartliving.model;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Pengujian DataKost. File CSV yang dipakai ada di folder sementara,
 * jadi data asli di folder data/ tidak ikut berubah.
 */
public class DataKostTest {

    @TempDir
    Path folder;

    private String fileKamar;
    private String fileTransaksi;
    private DataKost data;

    @BeforeEach
    void siapkanData() {
        fileKamar = folder.resolve("kamar.csv").toString();
        fileTransaksi = folder.resolve("transaksi.csv").toString();
        data = new DataKost(fileKamar, fileTransaksi);
        data.tambahKamar(new Kamar("101", 800000));
        data.tambahKamar(new Kamar("102", 850000));
    }

    @Test
    void testRupiah() {
        assertEquals("Rp800.000", DataKost.rupiah(800000));
        assertEquals("Rp0", DataKost.rupiah(0));
        assertEquals("Rp1.250.000", DataKost.rupiah(1250000));
    }

    @Test
    void testCariKamar() {
        assertNotNull(data.cariKamar("101"));
        assertNull(data.cariKamar("999"));
        assertNull(data.cariKamar(null));
    }

    @Test
    void testTambahKamarDuplikatDiabaikan() {
        data.tambahKamar(new Kamar("101", 999999));

        assertEquals(2, data.getDaftarKamar().size());
        assertEquals(800000, data.cariKamar("101").getHarga());
    }

    @Test
    void testIsiKamarAwalTidakDobel() {
        data.isiKamarAwal();

        // 101 dan 102 sudah ada, jadi total tetap 5 kamar
        assertEquals(5, data.getDaftarKamar().size());
        // kamar 102 yang sudah ada tidak ditimpa harga bawaan
        assertEquals(850000, data.cariKamar("102").getHarga());
    }

    @Test
    void testBayarAwalBerhasil() {
        boolean hasil = data.bayarAwal("101", "Lia", "08123456789", 400000);

        assertTrue(hasil);
        assertEquals("Pembayaran awal kamar 101 berhasil. Sisa tagihan: Rp400.000", data.getPesanTerakhir());
        assertEquals(1, data.getRiwayat().size());
        assertEquals("TRX-1", data.getRiwayat().get(0).getIdTransaksi());
    }

    @Test
    void testBayarAwalKamarTidakAda() {
        assertFalse(data.bayarAwal("999", "Lia", "08123456789", 400000));
        assertEquals("Kamar 999 tidak ditemukan.", data.getPesanTerakhir());
        assertTrue(data.getRiwayat().isEmpty());
    }

    @Test
    void testBayarAwalNamaKosongDitolak() {
        assertFalse(data.bayarAwal("101", "  ", "08123456789", 400000));
        assertFalse(data.bayarAwal("101", null, "08123456789", 400000));
        assertFalse(data.cariKamar("101").isTerisi());
    }

    @Test
    void testBayarAwalKomaPadaNamaDiganti() {
        data.bayarAwal("101", "Lia, Aulia", "08123456789", 400000);

        assertEquals("Lia  Aulia", data.cariKamar("101").getNamaPenghuni());
    }

    @Test
    void testBayarAwalGagalTidakMasukRiwayat() {
        assertFalse(data.bayarAwal("101", "Lia", "08123456789", 900000));
        assertTrue(data.getRiwayat().isEmpty());
    }

    @Test
    void testLunasiBerhasil() {
        data.bayarAwal("101", "Lia", "08123456789", 400000);

        boolean hasil = data.lunasi("101", 400000);

        assertTrue(hasil);
        assertEquals(0, data.cariKamar("101").getSisaTagihan());
        assertEquals("TRX-2", data.getRiwayat().get(1).getIdTransaksi());
    }

    @Test
    void testLunasiKamarTidakAda() {
        assertFalse(data.lunasi("999", 100000));
        assertEquals("Kamar 999 tidak ditemukan.", data.getPesanTerakhir());
    }

    @Test
    void testLunasiKamarKosong() {
        assertFalse(data.lunasi("102", 100000));
        assertEquals("Kamar 102 belum ada penghuninya.", data.getPesanTerakhir());
    }

    @Test
    void testDataTersimpanDanTerbacaLagi() {
        data.bayarAwal("101", "Lia", "08123456789", 400000);
        data.lunasi("101", 100000);

        // buat objek baru dari file yang sama, anggap program dibuka ulang
        DataKost dataBaru = new DataKost(fileKamar, fileTransaksi);

        assertEquals(2, dataBaru.getDaftarKamar().size());
        assertEquals(300000, dataBaru.cariKamar("101").getSisaTagihan());
        assertEquals("Lia", dataBaru.cariKamar("101").getNamaPenghuni());
        assertEquals(2, dataBaru.getRiwayat().size());
        assertEquals("Pelunasan", dataBaru.getRiwayat().get(1).getJenis());
    }

    @Test
    void testBarisCsvRusakDilewati() throws IOException {
        Files.write(Path.of(fileKamar), List.of(
                "nomor,harga,terisi,sisaTagihan,namaPenghuni,noHp",
                "201,700000,false,0,,",
                "105seka,950000,false,0,,",
                "202,abc,false,0,,",
                "203,700000"));

        DataKost dataBaru = new DataKost(fileKamar, fileTransaksi);

        // hanya baris 201 yang valid
        assertEquals(1, dataBaru.getDaftarKamar().size());
        assertEquals("201", dataBaru.getDaftarKamar().get(0).getNomor());
    }

    @Test
    void testFileBelumAdaMenghasilkanDataKosong() {
        DataKost kosong = new DataKost(folder.resolve("belum/ada.csv").toString(),
                folder.resolve("belum/ada2.csv").toString());

        assertTrue(kosong.getDaftarKamar().isEmpty());
        assertTrue(kosong.getRiwayat().isEmpty());
    }
}

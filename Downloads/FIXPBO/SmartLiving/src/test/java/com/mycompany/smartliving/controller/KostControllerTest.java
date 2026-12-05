package com.mycompany.smartliving.controller;

import static org.junit.jupiter.api.Assertions.*;

import com.mycompany.smartliving.model.DataKost;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Pengujian KostController (validasi input dan filter kamar).
 */
public class KostControllerTest {

    @TempDir
    Path folder;

    private KostController controller;

    @BeforeEach
    void siapkanController() {
        DataKost data = new DataKost(folder.resolve("kamar.csv").toString(),
                folder.resolve("transaksi.csv").toString());
        controller = new KostController(data);
        controller.siapkanDataAwal();
    }

    @Test
    void testSiapkanDataAwalMengisiLimaKamar() {
        assertEquals(5, controller.ambilKamar(KostController.FILTER_SEMUA).size());
    }

    @Test
    void testFilterKamarKosongDanFull() {
        controller.bayarAwal("101", "Lia", "08123456789", "400000");

        assertEquals(4, controller.ambilKamar(KostController.FILTER_KOSONG).size());
        assertEquals(1, controller.ambilKamar(KostController.FILTER_FULL).size());
        assertEquals(5, controller.ambilKamar(KostController.FILTER_SEMUA).size());
    }

    @Test
    void testFilterNullDianggapSemua() {
        assertEquals(5, controller.ambilKamar(null).size());
    }

    @Test
    void testBayarAwalNormal() {
        boolean hasil = controller.bayarAwal(" 101 ", " Lia ", "08123456789", " 400000 ");

        assertTrue(hasil);
        assertEquals(1, controller.ambilRiwayat().size());
        assertTrue(controller.getPesan().startsWith("Pembayaran awal kamar 101 berhasil"));
    }

    @Test
    void testBayarAwalKolomKosongMelemparException() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> controller.bayarAwal("101", "", "08123456789", "400000"));

        assertEquals("Semua kolom wajib diisi.", e.getMessage());
    }

    @Test
    void testBayarAwalInputNullMelemparException() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.bayarAwal(null, null, null, null));
    }

    @Test
    void testBayarAwalHpBukanAngkaMelemparException() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.bayarAwal("101", "Lia", "0812abc", "400000"));
    }

    @Test
    void testBayarAwalHpBatasDigit() {
        // 7 digit terlalu pendek, 8 digit boleh, 16 digit terlalu panjang
        assertThrows(IllegalArgumentException.class,
                () -> controller.bayarAwal("101", "Lia", "1234567", "400000"));
        assertThrows(IllegalArgumentException.class,
                () -> controller.bayarAwal("101", "Lia", "1234567890123456", "400000"));
        assertTrue(controller.bayarAwal("101", "Lia", "12345678", "400000"));
    }

    @Test
    void testBayarAwalJumlahBukanAngkaMelemparException() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> controller.bayarAwal("101", "Lia", "08123456789", "empat ratus ribu"));

        assertEquals("Jumlah bayar harus berupa angka.", e.getMessage());
    }

    @Test
    void testBayarAwalAngkaTerlaluBesarMelemparException() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.bayarAwal("101", "Lia", "08123456789", "99999999999"));
    }

    @Test
    void testBayarAwalKamarTidakAdaMengembalikanFalse() {
        assertFalse(controller.bayarAwal("999", "Lia", "08123456789", "400000"));
        assertEquals("Kamar 999 tidak ditemukan.", controller.getPesan());
    }

    @Test
    void testLunasiNormal() {
        controller.bayarAwal("101", "Lia", "08123456789", "400000");

        assertTrue(controller.lunasi("101", "400000"));
        assertEquals(2, controller.ambilRiwayat().size());
    }

    @Test
    void testLunasiKolomKosongMelemparException() {
        assertThrows(IllegalArgumentException.class, () -> controller.lunasi("", "100000"));
        assertThrows(IllegalArgumentException.class, () -> controller.lunasi("101", "   "));
    }

    @Test
    void testLunasiJumlahBukanAngkaMelemparException() {
        assertThrows(IllegalArgumentException.class, () -> controller.lunasi("101", "10.5"));
    }

    @Test
    void testLunasiKamarKosongMengembalikanFalse() {
        assertFalse(controller.lunasi("102", "100000"));
        assertEquals("Kamar 102 belum ada penghuninya.", controller.getPesan());
    }
}

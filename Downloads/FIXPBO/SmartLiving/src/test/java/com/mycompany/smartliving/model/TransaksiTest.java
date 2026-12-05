package com.mycompany.smartliving.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pengujian PembayaranAwal dan Pelunasan.
 */
public class TransaksiTest {

    private Kamar kamar;
    private Penghuni penghuni;

    @BeforeEach
    void siapkanData() {
        kamar = new Kamar("101", 800000);
        penghuni = new Penghuni("Lia", "08123456789");
    }

    // ---------- PembayaranAwal ----------

    @Test
    void testPembayaranAwalNormal() {
        Transaksi trx = new PembayaranAwal("TRX-1", 400000, kamar, penghuni);

        boolean hasil = trx.prosesTransaksi();

        assertTrue(hasil);
        assertTrue(kamar.isTerisi());
        assertEquals(400000, kamar.getSisaTagihan());
        assertEquals("Lia", kamar.getNamaPenghuni());
    }

    @Test
    void testPembayaranAwalLunasLangsung() {
        // batas atas: bayar sama dengan harga sewa, sisa tagihan jadi 0
        Transaksi trx = new PembayaranAwal("TRX-1", 800000, kamar, penghuni);

        assertTrue(trx.prosesTransaksi());
        assertEquals(0, kamar.getSisaTagihan());
    }

    @Test
    void testPembayaranAwalKamarSudahTerisi() {
        kamar.setTerisi(true);
        Transaksi trx = new PembayaranAwal("TRX-1", 400000, kamar, penghuni);

        assertFalse(trx.prosesTransaksi());
        assertEquals("Kamar 101 sudah terisi.", trx.getPesan());
    }

    @Test
    void testPembayaranAwalNominalNolDitolak() {
        Transaksi trx = new PembayaranAwal("TRX-1", 0, kamar, penghuni);

        assertFalse(trx.prosesTransaksi());
        assertFalse(kamar.isTerisi());
    }

    @Test
    void testPembayaranAwalNominalNegatifDitolak() {
        Transaksi trx = new PembayaranAwal("TRX-1", -5000, kamar, penghuni);

        assertFalse(trx.prosesTransaksi());
        assertEquals("Nominal pembayaran harus lebih dari 0.", trx.getPesan());
    }

    @Test
    void testPembayaranAwalMelebihiHarga() {
        Transaksi trx = new PembayaranAwal("TRX-1", 800001, kamar, penghuni);

        assertFalse(trx.prosesTransaksi());
        assertEquals("Nominal melebihi harga sewa kamar.", trx.getPesan());
        assertFalse(kamar.isTerisi());
    }

    // ---------- Pelunasan ----------

    // bantu: bikin kamar terisi dengan sisa tagihan tertentu
    private void isiKamar(int sisa) {
        kamar.setTerisi(true);
        kamar.setPenghuni(penghuni);
        kamar.setSisaTagihan(sisa);
    }

    @Test
    void testPelunasanSebagian() {
        isiKamar(400000);
        Transaksi trx = new Pelunasan("TRX-2", 150000, kamar);

        assertTrue(trx.prosesTransaksi());
        assertEquals(250000, kamar.getSisaTagihan());
    }

    @Test
    void testPelunasanPenuh() {
        isiKamar(400000);
        Transaksi trx = new Pelunasan("TRX-2", 400000, kamar);

        assertTrue(trx.prosesTransaksi());
        assertEquals(0, kamar.getSisaTagihan());
    }

    @Test
    void testPelunasanKamarKosong() {
        Transaksi trx = new Pelunasan("TRX-2", 100000, kamar);

        assertFalse(trx.prosesTransaksi());
        assertEquals("Kamar 101 belum ada penghuninya.", trx.getPesan());
    }

    @Test
    void testPelunasanSudahLunas() {
        isiKamar(0);
        Transaksi trx = new Pelunasan("TRX-2", 100000, kamar);

        assertFalse(trx.prosesTransaksi());
        assertEquals("Kamar 101 sudah lunas, tidak ada tagihan.", trx.getPesan());
    }

    @Test
    void testPelunasanNominalNegatifDitolak() {
        isiKamar(400000);
        Transaksi trx = new Pelunasan("TRX-2", -1, kamar);

        assertFalse(trx.prosesTransaksi());
        assertEquals(400000, kamar.getSisaTagihan());
    }

    @Test
    void testPelunasanMelebihiSisaTagihan() {
        isiKamar(400000);
        Transaksi trx = new Pelunasan("TRX-2", 400001, kamar);

        assertFalse(trx.prosesTransaksi());
        assertEquals("Nominal melebihi sisa tagihan.", trx.getPesan());
        assertEquals(400000, kamar.getSisaTagihan());
    }

    @Test
    void testJenisTransaksi() {
        assertEquals("Pembayaran Awal", new PembayaranAwal("TRX-1", 1, kamar, penghuni).getJenis());
        assertEquals("Pelunasan", new Pelunasan("TRX-2", 1, kamar).getJenis());
    }
}

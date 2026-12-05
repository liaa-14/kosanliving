package com.mycompany.smartliving.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Pengujian kelas Kamar.
 */
public class KamarTest {

    @Test
    void testKamarBaruKosong() {
        Kamar kamar = new Kamar("101", 800000);

        assertFalse(kamar.isTerisi());
        assertEquals("Kosong", kamar.getStatus());
        assertEquals("-", kamar.getNamaPenghuni());
        assertEquals(0, kamar.getSisaTagihan());
        assertNull(kamar.getPenghuni());
    }

    @Test
    void testKamarTerisi() {
        Kamar kamar = new Kamar("101", 800000);
        kamar.setTerisi(true);
        kamar.setPenghuni(new Penghuni("Lia", "08123456789"));

        assertEquals("Full", kamar.getStatus());
        assertEquals("Lia", kamar.getNamaPenghuni());
    }

    @Test
    void testSisaTagihanNegatifDiabaikan() {
        Kamar kamar = new Kamar("101", 800000);
        kamar.setSisaTagihan(300000);

        kamar.setSisaTagihan(-1);

        assertEquals(300000, kamar.getSisaTagihan());
    }

    @Test
    void testSisaTagihanNol() {
        Kamar kamar = new Kamar("101", 800000);
        kamar.setSisaTagihan(300000);

        kamar.setSisaTagihan(0);

        assertEquals(0, kamar.getSisaTagihan());
    }
}

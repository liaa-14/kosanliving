package com.mycompany.smartliving.model;

/**
 * Data penghuni kost (nama dan nomor HP).
 */
public class Penghuni {
    private final String nama;
    private final String noHp;

    /**
     * Membuat data penghuni baru.
     *
     * @param nama nama penghuni
     * @param noHp nomor HP penghuni
     */
    public Penghuni(String nama, String noHp) {
        this.nama = nama;
        this.noHp = noHp;
    }

    /**
     * @return nama penghuni
     */
    public String getNama() {
        return nama;
    }

    /**
     * @return nomor HP penghuni
     */
    public String getNoHp() {
        return noHp;
    }
}

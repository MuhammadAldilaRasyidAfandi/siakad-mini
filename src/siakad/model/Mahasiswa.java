package siakad.model;

import java.util.Locale;

/**
 * Record data mahasiswa (Praktikum 1 - Storing Object).
 * Field mengikuti modul (nim bertipe long, nama, asal) ditambah ipk.
 */
public final class Mahasiswa {

    private final long nim;
    private final String nama;
    private final String asal;
    private double ipk;

    public Mahasiswa(long nim, String nama, String asal, double ipk) {
        if (nim <= 0) {
            throw new IllegalArgumentException("NIM harus berupa bilangan positif.");
        }
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong.");
        }
        if (asal == null || asal.trim().isEmpty()) {
            throw new IllegalArgumentException("Asal tidak boleh kosong.");
        }
        this.nim = nim;
        this.nama = nama.trim();
        this.asal = asal.trim();
        setIpk(ipk);
    }

    public long getNim() {
        return nim;
    }

    public String getNama() {
        return nama;
    }

    public String getAsal() {
        return asal;
    }

    public double getIpk() {
        return ipk;
    }

    public void setIpk(double ipk) {
        if (Double.isNaN(ipk) || ipk < 0.0 || ipk > 4.0) {
            throw new IllegalArgumentException("IPK harus antara 0.00 dan 4.00.");
        }
        this.ipk = Math.round(ipk * 100) / 100.0;
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%-13d %-20s %-12s %4.2f", nim, nama, asal, ipk);
    }
}

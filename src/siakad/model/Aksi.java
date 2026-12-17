package siakad.model;

import java.util.Locale;

/** Catatan satu perubahan data yang disimpan pada Stack agar dapat dibatalkan (Undo). */
public class Aksi {

    public static final int TAMBAH = 1;
    public static final int HAPUS = 2;
    public static final int UBAH_IPK = 3;

    private final int jenis;
    private final Mahasiswa data;
    private final double ipkLama;
    private final double ipkBaru;

    public Aksi(int jenis, Mahasiswa data) {
        this(jenis, data, 0.0, 0.0);
    }

    public Aksi(int jenis, Mahasiswa data, double ipkLama, double ipkBaru) {
        this.jenis = jenis;
        this.data = data;
        this.ipkLama = ipkLama;
        this.ipkBaru = ipkBaru;
    }

    public int getJenis() {
        return jenis;
    }

    public Mahasiswa getData() {
        return data;
    }

    public double getIpkLama() {
        return ipkLama;
    }

    public double getIpkBaru() {
        return ipkBaru;
    }

    /** Judul pendek, mis. "Mengubah IPK". */
    public String judul() {
        switch (jenis) {
            case TAMBAH:
                return "Menambah mahasiswa";
            case HAPUS:
                return "Menghapus mahasiswa";
            default:
                return "Mengubah IPK";
        }
    }

    /** Rincian, mis. "Budi Baru (250605110100): 3.50 menjadi 3.90". */
    public String rincian() {
        String id = data.getNama() + " (" + data.getNim() + ")";
        return jenis == UBAH_IPK ? String.format(Locale.US, "%s: %.2f menjadi %.2f", id, ipkLama, ipkBaru) : id;
    }

    /** Kalimat sehari-hari yang menjelaskan aksi ini, mis. "Menambah Siti Aisyah (250605110014)". */
    public String kalimat() {
        String id = data.getNama() + " (" + data.getNim() + ")";
        switch (jenis) {
            case TAMBAH:
                return "Menambah " + id;
            case HAPUS:
                return "Menghapus " + id;
            default:
                return String.format(Locale.US, "Mengubah IPK %s dari %.2f menjadi %.2f", id, ipkLama, ipkBaru);
        }
    }
}

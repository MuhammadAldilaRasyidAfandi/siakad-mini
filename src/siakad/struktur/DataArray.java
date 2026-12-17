package siakad.struktur;

import java.util.Locale;
import siakad.model.Mahasiswa;

/**
 * Ordered array berisi object Mahasiswa, terurut menaik berdasarkan NIM (Praktikum 1).
 * Ukuran array bersifat fixed. Insert mencari posisi secara linier lalu menggeser item
 * yang lebih besar; pencarian berdasarkan NIM dapat memakai linear search atau binary search.
 */
public class DataArray {

    private final Mahasiswa[] a;
    private int nElemen;
    private int langkah; // jumlah elemen yang diperiksa pada pencarian terakhir

    public DataArray(int max) {
        if (max <= 0) {
            throw new IllegalArgumentException("Kapasitas harus positif.");
        }
        a = new Mahasiswa[max];
        nElemen = 0;
    }

    public int size() {
        return nElemen;
    }

    public int getKapasitas() {
        return a.length;
    }

    public boolean isFull() {
        return nElemen == a.length;
    }

    public int getLangkah() {
        return langkah;
    }

    public Mahasiswa get(int i) {
        if (i < 0 || i >= nElemen) {
            throw new IndexOutOfBoundsException("Indeks " + i);
        }
        return a[i];
    }

    /**
     * Menyisipkan data pada posisi yang sesuai urutan NIM.
     * Return false jika array penuh atau NIM sudah ada.
     */
    public boolean insert(Mahasiswa m) {
        if (isFull()) {
            return false;
        }
        int j;
        for (j = 0; j < nElemen; j++) {          // cari posisi secara linier
            if (a[j].getNim() == m.getNim()) {
                return false;                     // duplikat
            }
            if (a[j].getNim() > m.getNim()) {
                break;
            }
        }
        for (int k = nElemen; k > j; k--) {       // geser item yang lebih besar ke kanan
            a[k] = a[k - 1];
        }
        a[j] = m;
        nElemen++;
        return true;
    }

    /** Binary search berdasarkan NIM. Return indeks, atau -1 jika tidak ditemukan. */
    public int binarySearch(long nim) {
        langkah = 0;
        int batasBawah = 0;
        int batasAtas = nElemen - 1;
        while (batasBawah <= batasAtas) {
            int curIn = (batasBawah + batasAtas) >>> 1;
            langkah++;
            long kunci = a[curIn].getNim();
            if (kunci == nim) {
                return curIn;
            } else if (kunci < nim) {
                batasBawah = curIn + 1;
            } else {
                batasAtas = curIn - 1;
            }
        }
        return -1;
    }

    /** Linear search berdasarkan NIM (tidak memanfaatkan keterurutan). Return indeks atau -1. */
    public int linearSearch(long nim) {
        langkah = 0;
        for (int i = 0; i < nElemen; i++) {
            langkah++;
            if (a[i].getNim() == nim) {
                return i;
            }
        }
        return -1;
    }

    /** Mencari nama yang mengandung kata kunci (tidak peka huruf besar/kecil) secara linier. */
    public Mahasiswa[] cariNama(String kataKunci) {
        langkah = 0;
        String kunci = kataKunci.toLowerCase(Locale.ROOT);
        Mahasiswa[] sementara = new Mahasiswa[nElemen];
        int cocok = 0;
        for (int i = 0; i < nElemen; i++) {
            langkah++;
            if (a[i].getNama().toLowerCase(Locale.ROOT).contains(kunci)) {
                sementara[cocok++] = a[i];
            }
        }
        Mahasiswa[] hasil = new Mahasiswa[cocok];
        for (int i = 0; i < cocok; i++) {
            hasil[i] = sementara[i];
        }
        return hasil;
    }

    /** Menghapus data ber-NIM tertentu lalu menggeser item sesudahnya. Return data yang dihapus atau null. */
    public Mahasiswa delete(long nim) {
        int i = binarySearch(nim);
        if (i < 0) {
            return null;
        }
        Mahasiswa dihapus = a[i];
        for (int j = i; j < nElemen - 1; j++) {   // batas nElemen - 1 menghindari akses a[nElemen]
            a[j] = a[j + 1];
        }
        a[--nElemen] = null;
        return dihapus;
    }

    /** Salinan isi array (hanya bagian yang terpakai). Perubahan urutan pada salinan tidak memengaruhi data asli. */
    public Mahasiswa[] toArray() {
        Mahasiswa[] salinan = new Mahasiswa[nElemen];
        for (int i = 0; i < nElemen; i++) {
            salinan[i] = a[i];
        }
        return salinan;
    }
}

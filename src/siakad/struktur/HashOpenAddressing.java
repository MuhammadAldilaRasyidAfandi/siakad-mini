package siakad.struktur;

import siakad.model.Mahasiswa;

/**
 * Hash table dengan open addressing (Praktikum 8) sebagai indeks NIM. Dua teknik penanganan
 * tabrakan (collision) yang diminta modul:
 * <ul>
 * <li>QUADRATIC: quadratic probing, sel ke-i = (hash + i * i) mod ukuran</li>
 * <li>DOUBLE: double hashing, sel ke-i = (hash + i * hash2) mod ukuran</li>
 * </ul>
 * Fungsi hash utama adalah modular: NIM mod ukuran tabel. Ukuran tabel adalah bilangan prima.
 *
 * Penghapusan memakai penanda "bekas hapus" (tombstone). Jika sel hanya di-null-kan, pencarian
 * akan berhenti terlalu cepat dan data yang berada setelah sel tersebut pada urutan probe
 * tidak akan pernah ditemukan lagi.
 */
public class HashOpenAddressing {

    public static final int QUADRATIC = 1;
    public static final int DOUBLE = 2;

    private final Mahasiswa[] hashArray;
    private final boolean[] bekasHapus;
    private final int size;
    private final int mode;
    private final int c; // konstanta prima < size untuk fungsi hash kedua
    private int count;
    private int kolisi;
    private int langkah;

    public HashOpenAddressing(int size, int mode) {
        if (size < 3) {
            throw new IllegalArgumentException("Ukuran tabel minimal 3.");
        }
        if (mode != QUADRATIC && mode != DOUBLE) {
            throw new IllegalArgumentException("Teknik hash tidak dikenal: " + mode);
        }
        this.size = size;
        this.mode = mode;
        this.hashArray = new Mahasiswa[size];
        this.bekasHapus = new boolean[size];
        this.c = primaSebelum(size);
    }

    public static boolean isPrima(int x) {
        if (x < 2) {
            return false;
        }
        for (int i = 2; (long) i * i <= x; i++) {
            if (x % i == 0) {
                return false;
            }
        }
        return true;
    }

    /** Bilangan prima terkecil yang >= x. */
    public static int primaBerikutnya(int x) {
        int p = Math.max(x, 2);
        while (!isPrima(p)) {
            p++;
        }
        return p;
    }

    /** Bilangan prima terbesar yang < x (minimal 2). */
    public static int primaSebelum(int x) {
        int p = x - 1;
        while (p >= 2 && !isPrima(p)) {
            p--;
        }
        return p < 2 ? 2 : p;
    }

    public static String namaTeknik(int mode) {
        return mode == QUADRATIC ? "Quadratic probing" : "Double hashing";
    }

    public int hashFunc(long key) {
        return (int) (key % size);
    }

    /** Fungsi hash kedua: c - (key % c), hasilnya 1..c sehingga tidak pernah 0. */
    public int hashFunc2(long key) {
        return c - (int) (key % c);
    }

    /** Sel ke-i pada urutan probe untuk key tertentu (i = 0 adalah posisi hasil fungsi hash). */
    private int probe(long key, int i) {
        long h = hashFunc(key);
        if (mode == QUADRATIC) {
            return (int) ((h + (long) i * i) % size);
        }
        return (int) ((h + (long) i * hashFunc2(key)) % size);
    }

    /** Mencari indeks sel tempat key tersimpan, atau -1. Mengisi nilai langkah. */
    private int locate(long key) {
        langkah = 0;
        for (int i = 0; i < size; i++) {
            int idx = probe(key, i);
            langkah++;
            if (hashArray[idx] == null) {
                if (!bekasHapus[idx]) {
                    return -1; // sel benar-benar kosong: key pasti tidak ada
                }
            } else if (hashArray[idx].getNim() == key) {
                return idx;
            }
        }
        return -1;
    }

    /** Mencari data berdasarkan NIM. Null jika tidak ada. */
    public Mahasiswa find(long nim) {
        int idx = locate(nim);
        return idx < 0 ? null : hashArray[idx];
    }

    /** Menyimpan data. Return false jika NIM sudah ada. */
    public boolean insert(Mahasiswa m) {
        long key = m.getNim();
        if (locate(key) >= 0) {
            return false;
        }
        if (count == size) {
            throw new IllegalStateException("Tabel hash penuh.");
        }
        langkah = 0;
        for (int i = 0; i < size; i++) {
            int idx = probe(key, i);
            langkah++;
            if (hashArray[idx] == null) {
                hashArray[idx] = m;
                bekasHapus[idx] = false;
                count++;
                kolisi += i; // i sel terisi dilewati sebelum menemukan sel kosong
                return true;
            }
        }
        throw new IllegalStateException("Tidak menemukan sel kosong (beban tabel terlalu tinggi).");
    }

    /** Menghapus data berdasarkan NIM. false jika tidak ada. */
    public boolean delete(long nim) {
        int idx = locate(nim);
        if (idx < 0) {
            return false;
        }
        hashArray[idx] = null;
        bekasHapus[idx] = true;
        count--;
        return true;
    }

    /** Jumlah sel yang diperiksa pada find/insert/delete terakhir. */
    public int getLangkah() {
        return langkah;
    }

    /** Total tabrakan yang terjadi pada penyisipan sejak tabel dibuat. */
    public int getKolisi() {
        return kolisi;
    }

    public int jumlah() {
        return count;
    }

    public int ukuran() {
        return size;
    }

    public int getMode() {
        return mode;
    }

    public String nama() {
        return namaTeknik(mode);
    }

    /** Isi sel ke-i, atau null jika kosong. */
    public Mahasiswa itemDiSel(int sel) {
        return hashArray[sel];
    }

    /** true jika sel berstatus bekas hapus (tombstone). */
    public boolean isBekasHapus(int sel) {
        return bekasHapus[sel];
    }

    /** Indeks sel yang diperiksa, berurutan, saat mencari nim (untuk disorot pada tampilan). */
    public int[] jejakSel(long nim) {
        int[] sementara = new int[size];
        int n = 0;
        for (int i = 0; i < size; i++) {
            int idx = probe(nim, i);
            sementara[n++] = idx;
            if (hashArray[idx] == null) {
                if (!bekasHapus[idx]) {
                    break;
                }
            } else if (hashArray[idx].getNim() == nim) {
                break;
            }
        }
        int[] hasil = new int[n];
        for (int i = 0; i < n; i++) {
            hasil[i] = sementara[i];
        }
        return hasil;
    }

    /** Penjelasan langkah pencarian dalam bahasa sehari-hari: menghitung slot awal, lalu mengecek slot satu per satu. */
    public String jejak(long nim) {
        StringBuilder sb = new StringBuilder();
        sb.append("Hitung slot awal: ").append(nim).append(" dibagi ").append(size).append(" (ukuran tabel), sisanya ")
                .append(hashFunc(nim)).append(". Jadi pencarian dimulai dari slot ").append(hashFunc(nim)).append(".\n");
        if (mode == DOUBLE) {
            sb.append("Besar loncatan: ").append(c).append(" - (").append(nim).append(" mod ").append(c).append(") = ")
                    .append(hashFunc2(nim)).append(" slot, dipakai tiap kali slot yang dicek sudah terisi NIM lain.\n");
        }
        for (int i = 0; i < size; i++) {
            int idx = probe(nim, i);
            sb.append(i + 1).append(". Cek slot ").append(idx);
            if (hashArray[idx] == null) {
                if (bekasHapus[idx]) {
                    sb.append(": bekas hapus, lanjut mencari.\n");
                    continue;
                }
                sb.append(": kosong. NIM ini tidak ada di tabel.\n");
                return sb.toString();
            }
            if (hashArray[idx].getNim() == nim) {
                sb.append(": berisi NIM ini. DITEMUKAN.\n");
                return sb.toString();
            }
            sb.append(": sudah terisi NIM ").append(hashArray[idx].getNim()).append(" (tabrakan), coba slot berikutnya")
                    .append(mode == QUADRATIC ? " (slot awal + " + (i + 1) + " x " + (i + 1) + ").\n"
                            : " (slot awal + " + (i + 1) + " x loncatan).\n");
        }
        sb.append("Semua slot sudah dicek. NIM ini tidak ada di tabel.\n");
        return sb.toString();
    }
}

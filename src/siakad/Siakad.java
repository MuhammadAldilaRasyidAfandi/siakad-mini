package siakad;

import java.util.Locale;
import siakad.model.Aksi;
import siakad.model.Mahasiswa;
import siakad.struktur.BinaryTree;
import siakad.struktur.DataArray;
import siakad.struktur.HashOpenAddressing;
import siakad.struktur.QueueCircular;
import siakad.struktur.StackLinked;

/**
 * Lapisan logika aplikasi. Satu data mahasiswa disimpan pada tiga struktur sekaligus (array terurut,
 * binary search tree, hash table) dan semuanya selalu disinkronkan di sini. Setiap perubahan data
 * dicatat pada Stack agar bisa dibatalkan (Undo), dan dua loket layanan memakai Queue melingkar.
 * Kelas ini tidak mencetak apa pun; pesan kesalahan dikirim lewat exception agar mudah diuji.
 *
 * Peran tiap struktur: array terurut = penyimpanan utama dan pencarian NIM di halaman Data (binary search);
 * tabel hash = pencarian cepat data dari NIM untuk semua operasi (tambah, ubah IPK, hapus, antrian);
 * binary search tree = pencarian rentang NIM.
 */
public class Siakad {

    public static final int KAPASITAS = 100;
    public static final int KAPASITAS_LOKET = 5;
    private static final long BASE_NIM = 250605110000L;

    // Data contoh. Urutan sisip dipilih agar BST awal seimbang (tinggi 4) dan hash table
    // memperlihatkan beberapa tabrakan. NIM = BASE_NIM + sufiks.
    private static final int[] SUFIKS = {28, 14, 43, 9, 21, 35, 52, 4, 12, 17, 26, 33, 38, 45, 59};
    private static final String[] NAMA = {
        "Ahmad Fauzi", "Siti Aisyah", "Budi Santoso", "Dewi Lestari", "Rizky Pratama",
        "Nur Hidayah", "Fajar Nugroho", "Putri Amelia", "Muhammad Iqbal", "Anisa Rahma",
        "Dimas Prasetyo", "Laila Fitriani", "Yusuf Hakim", "Rina Maharani", "Zahra Salsabila"};
    private static final String[] ASAL = {
        "Malang", "Surabaya", "Jember", "Kediri", "Jakarta",
        "Blitar", "Semarang", "Bandung", "Yogyakarta", "Pasuruan",
        "Medan", "Banyuwangi", "Makassar", "Denpasar", "Probolinggo"};
    private static final double[] IPK = {
        3.72, 3.85, 3.40, 3.91, 3.55,
        3.72, 3.18, 3.66, 3.48, 3.85,
        3.25, 3.79, 3.30, 3.60, 3.95};

    private final DataArray data = new DataArray(KAPASITAS);
    private final BinaryTree pohon = new BinaryTree();
    private HashOpenAddressing indeks;
    private int strategi = HashOpenAddressing.DOUBLE;
    private final StackLinked<Aksi> undo = new StackLinked<Aksi>();
    private final QueueCircular<Mahasiswa> loket1 = new QueueCircular<Mahasiswa>(KAPASITAS_LOKET);
    private final QueueCircular<Mahasiswa> loket2 = new QueueCircular<Mahasiswa>(KAPASITAS_LOKET);

    // Catatan operasi terakhir yang memakai tabel hash (ditampilkan di halaman Tabel Hash)
    private HashOpenAddressing tabelAktivitas;
    private int[] jalurAktivitas = new int[0];
    private boolean ketemuAktivitas;
    private String aktivitasHash = "Belum ada operasi yang memakai tabel hash.";

    public Siakad(boolean muatContoh) {
        indeks = new HashOpenAddressing(ukuranTabel(0), strategi);
        if (muatContoh) {
            muatDataContoh();
        }
    }

    /**
     * Menambahkan data contoh yang belum ada (NIM yang sudah ada dilewati). Urutan sisip ke BST
     * mengikuti urutan contoh sehingga pohon seimbang. Karena ini bukan perubahan biasa dari pengguna,
     * riwayat undo dikosongkan. Return jumlah data yang ditambahkan.
     */
    public final int muatDataContoh() {
        int baru = 0;
        for (int i = 0; i < SUFIKS.length; i++) {
            long nim = BASE_NIM + SUFIKS[i];
            if (data.isFull() || data.binarySearch(nim) >= 0) {
                continue;
            }
            Mahasiswa m = new Mahasiswa(nim, NAMA[i], ASAL[i], IPK[i]);
            data.insert(m);
            pohon.insert(m);
            baru++;
        }
        bangunIndeks("Tabel hash disusun dari data yang ada.");
        while (!undo.isEmpty()) {
            undo.pop();
        }
        return baru;
    }

    // ------------------------------------------------------------------ akses struktur
    public DataArray getData() {
        return data;
    }

    public BinaryTree getPohon() {
        return pohon;
    }

    public HashOpenAddressing getIndeks() {
        return indeks;
    }

    public StackLinked<Aksi> getUndo() {
        return undo;
    }

    // ------------------------------------------------------------------ hash table
    /** Ukuran tabel (bilangan prima) yang menjaga beban di bawah 0,5 untuk n data. */
    public static int ukuranTabel(int n) {
        return HashOpenAddressing.primaBerikutnya(Math.max(11, 2 * n + 1));
    }

    public int getStrategiHash() {
        return strategi;
    }

    public void setStrategiHash(int baru) {
        if (baru != HashOpenAddressing.QUADRATIC && baru != HashOpenAddressing.DOUBLE) {
            throw new IllegalArgumentException("Teknik hash tidak dikenal: " + baru);
        }
        strategi = baru;
        bangunIndeks("Teknik diganti ke " + HashOpenAddressing.namaTeknik(baru) + ", semua data disusun ulang.");
    }

    private void bangunIndeks(String alasan) {
        indeks = new HashOpenAddressing(ukuranTabel(data.size()), strategi);
        for (int i = 0; i < data.size(); i++) {
            indeks.insert(data.get(i));
        }
        jalurAktivitas = new int[0];
        aktivitasHash = alasan + " Belum ada operasi yang memakainya sejak itu.";
    }

    /**
     * Mengambil mahasiswa berdasarkan NIM lewat tabel hash (rata-rata O(1)). Semua operasi yang butuh data
     * mahasiswa dari NIM memakai ini, dan keperluannya dicatat agar terlihat di halaman Tabel Hash.
     */
    private Mahasiswa cariLewatHash(long nim, String untuk) {
        Mahasiswa m = indeks.find(nim);
        int langkahCari = indeks.getLangkah();
        jalurAktivitas = indeks.jejakSel(nim);
        tabelAktivitas = indeks;
        ketemuAktivitas = m != null;
        aktivitasHash = untuk + " (NIM " + nim + "): "
                + (m != null ? "ditemukan di slot " + jalurAktivitas[jalurAktivitas.length - 1] : "tidak ditemukan")
                + " setelah memeriksa " + langkahCari + " slot.";
        return m;
    }

    private Mahasiswa wajibAda(long nim, String untuk, String pesanTidakAda) {
        Mahasiswa m = cariLewatHash(nim, untuk);
        if (m == null) {
            throw new IllegalArgumentException(pesanTidakAda);
        }
        return m;
    }

    /** Catatan operasi terakhir yang memakai tabel hash. */
    public String getAktivitasHash() {
        return aktivitasHash;
    }

    /** Slot yang diperiksa pada operasi terakhir; kosong bila tabel sudah dibangun ulang sesudahnya. */
    public int[] getJalurAktivitasHash() {
        return tabelAktivitas == indeks ? jalurAktivitas : new int[0];
    }

    public boolean isAktivitasHashKetemu() {
        return ketemuAktivitas && tabelAktivitas == indeks;
    }

    /** Mencari mahasiswa dengan NIM di antara dari dan sampai lewat binary search tree (cabang di luar rentang dilewati). */
    public Mahasiswa[] cariRentang(long dari, long sampai) {
        return pohon.cariRentang(dari, sampai);
    }

    // ------------------------------------------------------------------ operasi data
    /** Menyisipkan ke semua struktur tanpa mencatat undo. */
    private void sisipkan(Mahasiswa m) {
        if (data.isFull()) {
            throw new IllegalStateException("Data sudah penuh (maksimal " + KAPASITAS + " mahasiswa). Hapus data lama dulu.");
        }
        Mahasiswa kembar = cariLewatHash(m.getNim(), "Cek NIM kembar saat menambah");
        if (kembar != null) {
            throw new IllegalArgumentException("NIM " + m.getNim() + " sudah terdaftar atas nama " + kembar.getNama() + ".");
        }
        if (!data.insert(m)) { // pengaman: array menolak NIM yang sama walaupun tabel hash tidak mengenalinya
            throw new IllegalArgumentException("NIM " + m.getNim() + " sudah terdaftar.");
        }
        pohon.insert(m);
        if ((indeks.jumlah() + 1) * 2 > indeks.ukuran()) {
            bangunIndeks("Tabel terisi lebih dari separuh, jadi dibangun ulang menjadi " + ukuranTabel(data.size()) + " slot.");
        } else {
            indeks.insert(m);
        }
    }

    /** Menghapus dari semua struktur tanpa mencatat undo. */
    private Mahasiswa lepas(long nim) {
        Mahasiswa target = wajibAda(nim, "Mencari data untuk Hapus", "NIM " + nim + " tidak ditemukan.");
        int loket = loketMenunggu(nim);
        if (loket != 0) {
            throw new IllegalStateException(target.getNama() + " sedang menunggu di " + namaLoketPendek(loket)
                    + ". Layani antriannya dulu sebelum menghapus data.");
        }
        Mahasiswa m = data.delete(nim);
        pohon.delete(nim);
        indeks.delete(nim);
        return m;
    }

    public void tambah(Mahasiswa m) {
        sisipkan(m);
        undo.push(new Aksi(Aksi.TAMBAH, m));
    }

    public Mahasiswa hapus(long nim) {
        Mahasiswa m = lepas(nim);
        undo.push(new Aksi(Aksi.HAPUS, m));
        return m;
    }

    public void ubahIpk(long nim, double ipkBaru) {
        Mahasiswa m = wajibAda(nim, "Mencari data untuk Ubah IPK", "NIM " + nim + " tidak ditemukan.");
        double lama = m.getIpk();
        m.setIpk(ipkBaru);
        undo.push(new Aksi(Aksi.UBAH_IPK, m, lama, m.getIpk()));
    }

    /** Membatalkan perubahan terakhir (pop dari stack). Return kalimat yang menjelaskan hasilnya. */
    public String undo() {
        if (undo.isEmpty()) {
            throw new IllegalStateException("Belum ada perubahan yang bisa dibatalkan.");
        }
        Aksi a = undo.peek();
        Mahasiswa m = a.getData();
        String hasil;
        switch (a.getJenis()) {
            case Aksi.TAMBAH:
                lepas(m.getNim());
                hasil = "Dibatalkan: penambahan " + m.getNama() + ". Datanya dihapus lagi.";
                break;
            case Aksi.HAPUS:
                sisipkan(m);
                hasil = "Dibatalkan: penghapusan " + m.getNama() + ". Datanya dikembalikan.";
                break;
            default:
                m.setIpk(a.getIpkLama());
                hasil = String.format(Locale.US, "Dibatalkan: perubahan IPK %s. IPK kembali menjadi %.2f.", m.getNama(), a.getIpkLama());
        }
        undo.pop(); // baru dibuang dari stack jika pembatalan berhasil
        return hasil;
    }

    // ------------------------------------------------------------------ antrian layanan
    public QueueCircular<Mahasiswa> getLoket(int no) {
        if (no == 1) {
            return loket1;
        }
        if (no == 2) {
            return loket2;
        }
        throw new IllegalArgumentException("Loket tidak dikenal: " + no);
    }

    public static String namaLoketPendek(int no) {
        return "Loket " + no;
    }

    public static String namaLoket(int no) {
        return no == 1 ? "Loket 1 - Administrasi" : "Loket 2 - Dosen Wali";
    }

    /** Nomor loket tempat mahasiswa sedang menunggu, atau 0 jika tidak sedang antri. */
    public int loketMenunggu(long nim) {
        for (int no = 1; no <= 2; no++) {
            QueueCircular<Mahasiswa> q = getLoket(no);
            for (int i = 0; i < q.size(); i++) {
                if (q.get(i).getNim() == nim) {
                    return no;
                }
            }
        }
        return 0;
    }

    public void antri(int no, long nim) {
        QueueCircular<Mahasiswa> q = getLoket(no);
        Mahasiswa m = wajibAda(nim, "Mencari data untuk Masuk Antrian", "NIM " + nim + " belum terdaftar.");
        int sudah = loketMenunggu(nim);
        if (sudah != 0) {
            throw new IllegalStateException(m.getNama() + " sudah menunggu di " + namaLoketPendek(sudah) + ".");
        }
        if (q.isFull()) {
            throw new IllegalStateException(namaLoketPendek(no) + " sudah penuh (" + q.size() + " dari " + q.getKapasitas()
                    + "). Layani yang terdepan dulu atau pilih loket lain.");
        }
        q.insert(m);
    }

    public Mahasiswa layani(int no) {
        QueueCircular<Mahasiswa> q = getLoket(no);
        if (q.isEmpty()) {
            throw new IllegalStateException(namaLoketPendek(no) + " masih kosong. Belum ada yang bisa dilayani.");
        }
        return q.remove();
    }

    // ------------------------------------------------------------------ perbandingan pencarian
    /** Jumlah elemen/node/sel yang diperiksa untuk mencari NIM: {linear, binary, BST, hash}. */
    public int[] langkahCari(long nim) {
        data.linearSearch(nim);
        int linear = data.getLangkah();
        data.binarySearch(nim);
        int binary = data.getLangkah();
        pohon.find(nim);
        int bst = pohon.getLangkah();
        indeks.find(nim);
        int hash = indeks.getLangkah();
        return new int[] {linear, binary, bst, hash};
    }
}

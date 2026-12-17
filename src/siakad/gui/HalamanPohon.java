package siakad.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Timer;
import siakad.model.Mahasiswa;
import siakad.struktur.BinaryTree;

/** Halaman 4: peragaan binary search tree: cari NIM, kunjungi semua node, tambah, dan hapus. */
class HalamanPohon extends Halaman {
    private static final long serialVersionUID = 1L;

    private final Ui.Isian fNim = new Ui.Isian("Ketik NIM di sini", 18);
    private final TampilanPohon gambar = new TampilanPohon();
    private final JTextArea jelas = Ui.areaPenjelasan();
    private final Ui.Catatan lblInfo = Ui.catatan(" ", 700);
    private final JScrollPane spPohon = Ui.scroll(gambar);
    private final Ui.Tombol btnHapus;
    private Timer anim;

    HalamanPohon(PanelUtama app) {
        super(app, "Pohon Pencarian", "Lihat cara komputer mencari NIM dengan pohon.", "Binary Search Tree");

        Ui.Tombol btnCari = Ui.tombol("Cari NIM", Ui.UTAMA, KeyEvent.VK_C, "Cari NIM dan lihat jalur yang diperiksa (Enter)", e -> cari());
        Ui.Tombol btnMin = Ui.tombol("Terkecil", Ui.SEKUNDER, KeyEvent.VK_K, "Cari mahasiswa dengan NIM terkecil", e -> ekstrem(true));
        Ui.Tombol btnMax = Ui.tombol("Terbesar", Ui.SEKUNDER, KeyEvent.VK_B, "Cari mahasiswa dengan NIM terbesar", e -> ekstrem(false));
        Ui.Tombol btnIn = Ui.tombol("Inorder (urut NIM)", Ui.SEKUNDER, KeyEvent.VK_I, "Kunjungi: kiri, node, kanan. Hasilnya terurut dari NIM terkecil",
                e -> kunjungi(BinaryTree.INORDER, "Inorder", "kunjungi cabang kiri dulu, lalu node itu sendiri, lalu cabang kanan. Hasilnya otomatis terurut dari NIM terkecil ke terbesar."));
        Ui.Tombol btnPre = Ui.tombol("Preorder", Ui.SEKUNDER, KeyEvent.VK_P, "Kunjungi: node, kiri, kanan",
                e -> kunjungi(BinaryTree.PREORDER, "Preorder", "kunjungi node itu sendiri dulu, lalu cabang kiri, lalu cabang kanan."));
        Ui.Tombol btnPost = Ui.tombol("Postorder", Ui.SEKUNDER, KeyEvent.VK_O, "Kunjungi: kiri, kanan, node",
                e -> kunjungi(BinaryTree.POSTORDER, "Postorder", "kunjungi cabang kiri, lalu cabang kanan, baru node itu sendiri."));
        Ui.Tombol btnTambah = Ui.tombol("+ Tambah Mahasiswa", Ui.UTAMA, KeyEvent.VK_T, "Tambah mahasiswa baru lalu lihat di mana node-nya berada", e -> tambah());
        btnHapus = Ui.tombol("Hapus Mahasiswa Ini", Ui.BAHAYA, KeyEvent.VK_H, "Hapus mahasiswa yang NIM-nya ada di kolom isian", e -> hapus());
        fNim.addActionListener(e -> cari());
        gambar.setPemilih(nim -> {
            fNim.setText(String.valueOf(nim));
            cari();
        });

        JPanel kontrol = Ui.tumpuk(12,
                Ui.baris(fNim, btnCari, btnMin, btnMax),
                Ui.baris(Ui.labelBaris("Kunjungi semua:"), btnIn, btnPre, btnPost),
                Ui.baris(btnTambah, btnHapus));

        JPanel isiPohon = new JPanel(new BorderLayout(0, 8));
        isiPohon.setOpaque(false);
        isiPohon.add(Ui.legenda(Color.WHITE, Tema.UTAMA, "Mahasiswa", Tema.SOROT, Tema.SOROT_TEPI, "Jalur diperiksa",
                Tema.UTAMA, Tema.UTAMA_GELAP, "Ditemukan / dikunjungi"), BorderLayout.NORTH);
        spPohon.setPreferredSize(new Dimension(100, 300));
        isiPohon.add(spPohon, BorderLayout.CENTER);
        isiPohon.add(lblInfo, BorderLayout.SOUTH);

        jelas.setText(awal());
        JScrollPane spJelas = Ui.scroll(jelas);
        spJelas.setPreferredSize(new Dimension(100, 190));

        isi(Ui.tumpuk(14, new Ui.Kartu(null, kontrol), new Ui.Kartu("Gambar pohon", isiPohon), new Ui.Kartu("Penjelasan langkah", spJelas)), true);
        info("Ketik NIM lalu klik Cari NIM, atau langsung klik sebuah lingkaran pada gambar pohon. Jalur yang diperiksa akan menyala kuning.");
    }

    private static String awal() {
        return "Cara membaca pohon: NIM yang lebih kecil dari sebuah node berada di cabang kiri, NIM yang lebih besar berada di cabang kanan. "
                + "Karena itu setiap langkah pencarian membuang separuh sisa pohon, sehingga komputer tidak perlu memeriksa semua mahasiswa.\n\n"
                + "Pohon ini juga dipakai aplikasi untuk pencarian rentang NIM di halaman Data Mahasiswa (ketik dua NIM dipisah tanda minus): cabang yang pasti di luar rentang dilewati, jadi hanya sebagian node yang diperiksa.\n\n"
                + "Klik sebuah lingkaran pada gambar, atau ketik NIM lalu klik Cari NIM, untuk melihat langkah-langkahnya di sini.";
    }

    @Override
    protected JComponent fokusAwal() {
        return fNim;
    }

    private void stopAnim() {
        if (anim != null) {
            anim.stop();
            anim = null;
        }
    }

    @Override
    public void segarkan() {
        BinaryTree p = sis.getPohon();
        gambar.set(p.lihatAkar());
        int n = p.size(), t = p.height();
        String s = n == 0 ? "Pohon masih kosong." : "Pohon berisi " + n + " mahasiswa dengan tinggi " + t
                + " tingkat. Semakin rendah pohonnya, semakin sedikit langkah pencarian.";
        if (n >= 5 && t >= (32 - Integer.numberOfLeadingZeros(n)) + 3) {
            s += " Pohon ini timpang karena data dimasukkan hampir berurutan, sehingga pencarian jadi lebih lambat.";
        }
        lblInfo.setHtml(s);
        btnHapus.setEnabled(n > 0);
        spPohon.setPreferredSize(new Dimension(100, Math.max(230, Math.min(520, gambar.getPreferredSize().height + 6))));
        spPohon.revalidate();
    }

    private void cari() {
        stopAnim();
        long nim;
        try {
            nim = nimDari(fNim.getText());
        } catch (IllegalArgumentException e) {
            gagal(e.getMessage());
            return;
        }
        BinaryTree p = sis.getPohon();
        Mahasiswa m = p.find(nim);
        int langkah = p.getLangkah();
        gambar.sorot(p.jalur(nim), m != null ? nim : -1);
        gambar.setTerpilih(m != null ? nim : -1);
        jelas.setText(p.telusuri(nim));
        jelas.setCaretPosition(0);
        if (m != null) {
            berhasil("Ditemukan: " + m.getNama() + ". Pohon hanya memeriksa " + langkah + " dari " + p.size() + " mahasiswa untuk mencapainya (jalur kuning).");
        } else {
            info("NIM " + nim + " tidak ada di pohon. Pencarian berhenti setelah memeriksa " + langkah + " mahasiswa, saat sudah tidak ada cabang lagi.");
        }
    }

    private void ekstrem(boolean kecil) {
        stopAnim();
        BinaryTree p = sis.getPohon();
        Mahasiswa m = kecil ? p.min() : p.max();
        if (m == null) {
            info("Pohon masih kosong, jadi belum ada NIM terkecil atau terbesar.");
            return;
        }
        fNim.setText(String.valueOf(m.getNim()));
        gambar.sorot(p.jalur(m.getNim()), m.getNim());
        gambar.setTerpilih(m.getNim());
        jelas.setText((kecil ? "Mencari NIM terkecil: mulai dari akar, lalu terus belok ke KIRI sampai tidak ada cabang kiri lagi.\n"
                : "Mencari NIM terbesar: mulai dari akar, lalu terus belok ke KANAN sampai tidak ada cabang kanan lagi.\n")
                + "Node terakhir yang dicapai adalah " + (kecil ? "yang terkecil: " : "yang terbesar: ") + m.getNama() + " (NIM " + m.getNim() + ").");
        berhasil((kecil ? "NIM terkecil: " : "NIM terbesar: ") + m.getNama() + " (" + m.getNim() + ").");
    }

    private void kunjungi(int jenis, String nama, String aturan) {
        stopAnim();
        final Mahasiswa[] hasil = sis.getPohon().traverse(jenis);
        if (hasil.length == 0) {
            info("Pohon masih kosong, belum ada yang bisa dikunjungi.");
            return;
        }
        final long[] urut = new long[hasil.length];
        for (int i = 0; i < hasil.length; i++) {
            urut[i] = hasil[i].getNim();
        }
        gambar.setTerpilih(-1);
        gambar.setUrutan(urut, 0);
        jelas.setText(nama + ": " + aturan + "\n\n");
        info("Menelusuri pohon dengan cara " + nama + ". Angka pada gambar menunjukkan urutan kunjungan.");
        final int[] k = {0};
        anim = new Timer(420, e -> {
            if (k[0] >= hasil.length) {
                stopAnim();
                jelas.append("\nSelesai: " + hasil.length + " mahasiswa sudah dikunjungi.");
                berhasil(nama + " selesai: " + hasil.length + " mahasiswa dikunjungi sesuai nomor pada gambar.");
                return;
            }
            Mahasiswa m = hasil[k[0]++];
            gambar.setUrutan(urut, k[0]);
            jelas.append(k[0] + ". " + m.getNama() + " (NIM " + m.getNim() + ")\n");
            jelas.setCaretPosition(jelas.getDocument().getLength());
        });
        anim.start();
    }

    private void tambah() {
        stopAnim();
        Mahasiswa m = DialogMahasiswa.tambah(this, sis);
        if (m != null) {
            app.segarkanSemua();
            fNim.setText(String.valueOf(m.getNim()));
            cari();
            berhasil(m.getNama() + " ditambahkan sebagai node baru. Jalur kuning menunjukkan perbandingan NIM dari akar sampai menemukan tempat kosong.");
        }
    }

    private String kasusHapus(long nim) {
        BinaryTree.Simpul s = sis.getPohon().lihatAkar();
        while (s != null && s.data.getNim() != nim) {
            s = nim < s.data.getNim() ? s.kiri : s.kanan;
        }
        if (s == null) {
            return "";
        }
        if (s.kiri == null && s.kanan == null) {
            return "Node ini tidak punya anak, jadi langsung dilepas dari pohon.";
        }
        if (s.kiri == null || s.kanan == null) {
            return "Node ini punya satu anak, jadi posisinya digantikan oleh anaknya.";
        }
        return "Node ini punya dua anak, jadi posisinya digantikan oleh penerusnya, yaitu NIM terkecil di cabang kanan.";
    }

    private void hapus() {
        stopAnim();
        final long nim;
        try {
            nim = nimDari(fNim.getText());
        } catch (IllegalArgumentException e) {
            gagal(e.getMessage());
            return;
        }
        final Mahasiswa m = sis.getPohon().find(nim);
        if (m == null) {
            gagal("NIM " + nim + " tidak ada di pohon, jadi tidak ada yang bisa dihapus.");
            return;
        }
        final String kasus = kasusHapus(nim);
        int pilihan = JOptionPane.showOptionDialog(this,
                "<html>Hapus <b>" + Ui.esc(m.getNama()) + "</b> (NIM " + nim + ") dari data?<br>" + Ui.esc(kasus)
                        + "<br>Anda masih bisa membatalkannya dengan tombol Batalkan.</html>",
                "Hapus mahasiswa", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, new Object[] {"Hapus", "Batal"}, "Batal");
        if (pilihan != 0) {
            return;
        }
        jalankan(() -> {
            sis.hapus(nim);
            gambar.bersihkanSorotan();
            gambar.setTerpilih(-1);
            fNim.setText("");
            jelas.setText(m.getNama() + " dihapus dari pohon. " + kasus + "\nPohon menyesuaikan diri otomatis; hasilnya terlihat pada gambar.");
            berhasil(m.getNama() + " dihapus. " + kasus);
        });
    }
}

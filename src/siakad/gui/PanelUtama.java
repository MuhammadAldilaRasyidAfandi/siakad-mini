package siakad.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import siakad.Siakad;
import siakad.model.Mahasiswa;

/** Menu samping, area halaman, dan baris ringkasan di bagian bawah. */
class PanelUtama extends JPanel {
    private static final long serialVersionUID = 1L;

    static final String[] JUDUL = {"Data Mahasiswa", "Antrian Layanan", "Riwayat dan Undo", "Pohon Pencarian", "Tabel Hash"};
    static final String[] KETERANGAN = {"Lihat, tambah, ubah, hapus, cari", "Ambil nomor, panggil antrian", "Batalkan perubahan terakhir",
        "Cara mencari NIM dengan pohon", "Cara mencari NIM dengan hash"};

    private transient final Siakad sis;
    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);
    private final Halaman[] halaman;
    private final Ui.Nav[] nav = new Ui.Nav[5];
    private final JLabel ringkas = new JLabel(" ");
    private int aktif = -1;
    private transient Runnable sesudahSegar;

    PanelUtama(Siakad sis) {
        super(new BorderLayout());
        this.sis = sis;
        halaman = new Halaman[] {new HalamanData(this), new HalamanAntrian(this), new HalamanUndo(this), new HalamanPohon(this), new HalamanHash(this)};

        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(Color.WHITE);
        menu.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Tema.GARIS));
        JLabel kepala = Ui.teks("MENU", 12.5f, true, Tema.REDUP);
        kepala.setBorder(new EmptyBorder(18, 22, 8, 10));
        kepala.setAlignmentX(LEFT_ALIGNMENT);
        menu.add(kepala);
        ButtonGroup grup = new ButtonGroup();
        for (int i = 0; i < nav.length; i++) {
            final int no = i;
            nav[i] = new Ui.Nav(JUDUL[i], KETERANGAN[i]);
            nav[i].setToolTipText(JUDUL[i] + " (Ctrl+" + (i + 1) + ")");
            nav[i].addActionListener(e -> buka(no));
            nav[i].setAlignmentX(LEFT_ALIGNMENT);
            grup.add(nav[i]);
            menu.add(nav[i]);
            isi.add(halaman[i], "h" + i);
        }
        menu.add(Box.createVerticalGlue());
        JLabel bantu = Ui.catatan("Bingung cara memakainya?<br>Tekan <b>F1</b> atau klik tombol <b>Bantuan</b>.", 210);
        bantu.setBorder(new EmptyBorder(10, 22, 20, 10));
        bantu.setAlignmentX(LEFT_ALIGNMENT);
        menu.add(bantu);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBackground(Color.WHITE);
        bawah.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.GARIS));
        ringkas.setFont(Tema.f(13.5f));
        ringkas.setForeground(Tema.REDUP);
        ringkas.setBorder(new EmptyBorder(8, 26, 8, 26));
        bawah.add(ringkas, BorderLayout.CENTER);

        add(menu, BorderLayout.WEST);
        add(isi, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
        buka(0);
    }

    Siakad sis() {
        return sis;
    }

    void setSesudahSegar(Runnable r) {
        this.sesudahSegar = r;
        segarkanSemua();
    }

    void buka(int i) {
        if (i < 0 || i >= halaman.length) {
            return;
        }
        aktif = i;
        nav[i].setSelected(true);
        kartu.show(isi, "h" + i);
        halaman[i].dibuka();
    }

    /** Membatalkan perubahan terakhir dan menampilkan hasilnya pada halaman yang sedang dibuka. */
    void batalkan() {
        final Halaman h = halaman[aktif];
        h.jalankan(() -> h.berhasil(sis.undo()));
    }

    void segarkanSemua() {
        for (Halaman h : halaman) {
            h.segarkan();
        }
        ringkas.setText(sis.getData().size() + " mahasiswa tersimpan     |     " + ringkasLoket(1) + "     |     " + ringkasLoket(2)
                + "     |     Perubahan yang bisa dibatalkan: " + sis.getUndo().size());
        if (sesudahSegar != null) {
            sesudahSegar.run();
        }
    }

    private String ringkasLoket(int no) {
        siakad.struktur.QueueCircular<Mahasiswa> q = sis.getLoket(no);
        String isi = q.isEmpty() ? "kosong" : q.isFull() ? "penuh (" + q.size() + " dari " + q.getKapasitas() + ")" : q.size() + " dari " + q.getKapasitas();
        return Siakad.namaLoketPendek(no) + ": " + isi;
    }
}

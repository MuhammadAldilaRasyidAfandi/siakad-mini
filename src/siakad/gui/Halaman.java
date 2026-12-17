package siakad.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import siakad.Siakad;

/**
 * Kerangka yang sama untuk setiap halaman: judul, kalimat penjelasan singkat, nama struktur data
 * yang diperagakan, dan satu bilah pesan yang selalu berada di tempat yang sama.
 */
abstract class Halaman extends JPanel implements Segar {
    private static final long serialVersionUID = 1L;
    protected final PanelUtama app;
    protected final transient Siakad sis;
    private final Ui.Notifikasi notif = new Ui.Notifikasi();

    Halaman(PanelUtama app, String judul, String keterangan, String struktur) {
        super(new BorderLayout(0, 14));
        this.app = app;
        this.sis = app.sis();
        setBackground(Tema.LATAR);
        setBorder(new EmptyBorder(20, 26, 16, 26));

        JLabel j = Ui.teks(judul, 26, true, Tema.TEKS);
        JLabel k = Ui.teks(keterangan, 15, false, Tema.REDUP);
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        teks.add(j);
        teks.add(Box.createVerticalStrut(3));
        teks.add(k);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        kanan.setOpaque(false);
        kanan.add(new Ui.Chip("Struktur data: " + struktur));

        JPanel baris = new JPanel(new BorderLayout(12, 0));
        baris.setOpaque(false);
        baris.add(teks, BorderLayout.CENTER);
        baris.add(kanan, BorderLayout.EAST);

        JPanel atas = new JPanel(new BorderLayout(0, 12));
        atas.setOpaque(false);
        atas.add(baris, BorderLayout.NORTH);
        atas.add(notif, BorderLayout.CENTER);
        add(atas, BorderLayout.NORTH);
    }

    /** Memasang isi halaman. gulung = true bila halaman boleh bergulir ke bawah pada layar pendek. */
    protected void isi(JComponent c, boolean gulung) {
        add(gulung ? Ui.gulung(c, false) : c, BorderLayout.CENTER);
    }

    /** Halaman yang isinya mengikuti tinggi jendela, tetapi bergulir bila jendela terlalu pendek. */
    protected void isiMengisi(JComponent c) {
        add(Ui.gulung(c, true), BorderLayout.CENTER);
    }

    void info(String pesan) {
        notif.tampil(Ui.Notifikasi.INFO, pesan);
    }

    void berhasil(String pesan) {
        notif.tampil(Ui.Notifikasi.BERHASIL, pesan);
    }

    void gagal(String pesan) {
        notif.tampil(Ui.Notifikasi.GAGAL, pesan);
    }

    /** Menjalankan aksi; aturan yang dilanggar ditampilkan sebagai pesan, lalu seluruh halaman disegarkan. */
    void jalankan(Runnable r) {
        try {
            r.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            gagal(e.getMessage());
        } catch (RuntimeException e) {
            gagal("Terjadi kesalahan yang tidak terduga: " + e);
        }
        app.segarkanSemua();
    }

    /** Membaca NIM dari isian; kesalahan dijelaskan dalam kalimat yang jelas. */
    static long nimDari(String teks) {
        String t = teks == null ? "" : teks.trim();
        if (t.isEmpty()) {
            throw new IllegalArgumentException("Ketik NIM-nya dulu di kolom isian.");
        }
        if (!t.matches("\\d+")) {
            throw new IllegalArgumentException("NIM hanya boleh berisi angka, tanpa spasi atau huruf.");
        }
        if (t.length() > 18) {
            throw new IllegalArgumentException("NIM terlalu panjang. NIM biasanya terdiri dari 12 angka.");
        }
        return Long.parseLong(t);
    }

    /** Komponen yang menerima fokus keyboard pertama kali saat halaman dibuka. */
    protected JComponent fokusAwal() {
        return null;
    }

    void dibuka() {
        segarkan();
        JComponent c = fokusAwal();
        if (c != null) {
            c.requestFocusInWindow();
        }
    }
}

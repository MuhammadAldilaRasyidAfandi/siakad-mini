package siakad.gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.StyleSheet;

/** Panduan singkat: cara memakai tiap halaman, pintasan keyboard, dan arti lima struktur data. */
class DialogBantuan extends JDialog {
    private static final long serialVersionUID = 1L;

    static void tampil(Component induk) {
        new DialogBantuan(induk).setVisible(true);
    }

    private DialogBantuan(Component induk) {
        super(induk == null ? null : SwingUtilities.getWindowAncestor(induk), "Bantuan - Cara memakai SIAKAD Mini",
                Dialog.ModalityType.APPLICATION_MODAL);

        HTMLEditorKit kit = new HTMLEditorKit();
        StyleSheet css = kit.getStyleSheet();
        String keluarga = Tema.f(14).getFamily();
        css.addRule("body { font-family: '" + keluarga + "'; font-size: 14px; color: #1D2733; }");
        css.addRule("h2 { color: #0A4F44; font-size: 21px; margin-bottom: 2px; }");
        css.addRule("h3 { color: #0A4F44; font-size: 16px; margin-top: 14px; margin-bottom: 2px; }");
        css.addRule("p { margin-top: 2px; margin-bottom: 4px; }");
        css.addRule("li { margin-bottom: 3px; }");

        JEditorPane teks = new JEditorPane();
        teks.setEditorKit(kit);
        teks.setEditable(false);
        teks.setText(isi());
        teks.setCaretPosition(0);
        teks.getAccessibleContext().setAccessibleName("Teks bantuan");

        JScrollPane sp = new JScrollPane(teks);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setPreferredSize(new java.awt.Dimension(700, 520));
        sp.getVerticalScrollBar().setUnitIncrement(24);

        Ui.Tombol tutup = Ui.tombol("Tutup", Ui.UTAMA, KeyEvent.VK_T, "Tutup bantuan (Esc)", e -> dispose());
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 12));
        bawah.setBackground(Tema.LATAR);
        bawah.add(tutup);

        JPanel isi = new JPanel(new BorderLayout());
        isi.add(sp, BorderLayout.CENTER);
        isi.add(bawah, BorderLayout.SOUTH);
        setContentPane(isi);
        getRootPane().setDefaultButton(null);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
        setLocationRelativeTo(induk);
        tutup.requestFocusInWindow();
    }

    private static String isi() {
        return "<html><body style='margin:16px 22px'>"
                + "<h2>Cara memakai SIAKAD Mini</h2>"
                + "<p>Pilih halaman lewat menu di sisi kiri. Setiap halaman punya kotak pesan berwarna di bagian atas: "
                + "di situ Anda akan melihat petunjuk, hasil yang berhasil, atau penjelasan jika sesuatu belum bisa dilakukan. "
                + "Semua perubahan data bisa dibatalkan dengan tombol <b>Batalkan</b> di pojok kanan atas.</p>"

                + "<h3>1. Data Mahasiswa</h3>"
                + "<p>Daftar mahasiswa yang selalu terurut menurut NIM.</p><ul>"
                + "<li><b>Mencari:</b> ketik NIM (angka), sebagian nama, atau rentang NIM (dua NIM dipisah tanda minus, misalnya 250605110010-250605110030), lalu tekan Enter. Klik <b>Tampilkan Semua</b> untuk kembali.</li>"
                + "<li><b>Menambah:</b> klik <b>Tambah Mahasiswa</b>, isi kolomnya, lalu Simpan.</li>"
                + "<li><b>Mengubah IPK atau menghapus:</b> klik satu baris di tabel dulu (atau klik kanan pada baris), lalu pilih tombolnya.</li></ul>"

                + "<h3>2. Antrian Layanan</h3>"
                + "<p>Ada dua loket. Pilih mahasiswa dan loket, lalu klik <b>Masuk Antrian</b>. "
                + "Klik <b>Layani yang Terdepan</b> untuk memanggil orang yang paling lama menunggu. "
                + "Setiap loket hanya menampung 5 orang, dan satu mahasiswa hanya boleh menunggu di satu loket.</p>"

                + "<h3>3. Riwayat dan Undo</h3>"
                + "<p>Setiap kali Anda menambah, mengubah IPK, atau menghapus data, catatannya ditumpuk di sini. "
                + "Tombol <b>Batalkan</b> selalu membatalkan perubahan yang paling baru. (Antrian layanan tidak ikut dicatat.)</p>"

                + "<h3>4. Pohon Pencarian</h3>"
                + "<p>Memperlihatkan cara komputer mencari NIM dengan pohon. Ketik NIM lalu klik <b>Cari NIM</b>, "
                + "atau klik langsung sebuah lingkaran di gambar pohon. Jalur yang diperiksa akan menyala kuning dan dijelaskan langkah demi langkah. Pohon ini juga dipakai untuk pencarian rentang NIM di halaman Data Mahasiswa.</p>"

                + "<h3>5. Tabel Hash</h3>"
                + "<p>Memperlihatkan cara komputer mencari NIM dengan tabel hash: NIM diubah menjadi nomor slot, lalu langsung diperiksa. "
                + "Pilih teknik penanganan tabrakan di bagian atas, lalu coba cari NIM untuk melihat slot mana saja yang diperiksa. Aplikasi memakai tabel ini setiap kali mencari data dari NIM (tambah, ubah IPK, hapus, antrian), dan slot yang dipakai operasi terakhir menyala di gambar tabel.</p>"

                + "<h3>Pintasan keyboard</h3><ul>"
                + "<li><b>Ctrl+1 sampai Ctrl+5</b>: pindah ke halaman 1 sampai 5</li>"
                + "<li><b>Ctrl+Z</b>: batalkan perubahan terakhir</li>"
                + "<li><b>F1</b>: membuka bantuan ini</li>"
                + "<li><b>Enter</b> pada kolom pencarian atau isian: menjalankan pencarian atau menyimpan</li>"
                + "<li><b>Esc</b>: menutup jendela isian</li>"
                + "<li><b>Alt + huruf bergaris bawah</b> pada tombol: menekan tombol itu</li>"
                + "<li><b>Tab</b> / <b>Shift+Tab</b>: berpindah antar kolom dan tombol</li></ul>"

                + "<h3>Lima struktur data yang dipakai</h3><ul>"
                + "<li><b>Array terurut</b> - menyimpan daftar mahasiswa, selalu urut NIM. Binary search dipakai untuk pencarian NIM di halaman Data.</li>"
                + "<li><b>Queue (antrian) melingkar</b> - yang datang lebih dulu dilayani lebih dulu; array dipakai berputar.</li>"
                + "<li><b>Stack (tumpukan)</b> - yang terakhir masuk adalah yang pertama keluar; dipakai untuk Undo.</li>"
                + "<li><b>Binary Search Tree (pohon pencarian)</b> - NIM lebih kecil ke kiri, lebih besar ke kanan. Dipakai untuk pencarian rentang NIM.</li>"
                + "<li><b>Hash Table</b> - NIM diubah rumus menjadi nomor slot sehingga pencarian nyaris langsung. Dipakai aplikasi untuk menemukan data dari NIM saat tambah, ubah IPK, hapus, dan antrian.</li></ul>"
                + "</body></html>";
    }
}

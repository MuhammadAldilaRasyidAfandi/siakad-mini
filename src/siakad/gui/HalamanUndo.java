package siakad.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import javax.swing.DefaultListModel;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import siakad.model.Aksi;

/** Halaman 3: tumpukan (stack) perubahan data dan tombol untuk membatalkan yang paling baru. */
class HalamanUndo extends Halaman {
    private static final long serialVersionUID = 1L;

    private final DefaultListModel<Aksi> model = new DefaultListModel<Aksi>();
    private final JList<Aksi> daftar = new JList<Aksi>(model);
    private final Ui.Catatan lblTerakhir = Ui.catatan(" ", 290);
    private final Ui.Tombol btnUndo;
    private final CardLayout kartuIsi = new CardLayout();
    private final JPanel isiDaftar = new JPanel(kartuIsi);

    /** Satu baris riwayat: nomor urut dari puncak tumpukan, judul aksi, dan rinciannya. */
    private static class Baris extends JPanel implements ListCellRenderer<Aksi> {
        private static final long serialVersionUID = 1L;
        private final JLabel nomor = new JLabel();
        private final JLabel judul = new JLabel();
        private final JLabel rincian = new JLabel();

        Baris() {
            super(new BorderLayout(14, 0));
            setBorder(new EmptyBorder(8, 14, 8, 14));
            nomor.setPreferredSize(new Dimension(78, 24));
            nomor.setVerticalAlignment(SwingConstants.TOP);
            judul.putClientProperty("html.disable", Boolean.TRUE);
            rincian.putClientProperty("html.disable", Boolean.TRUE);
            JPanel teks = new JPanel(new GridLayout(2, 1, 0, 2));
            teks.setOpaque(false);
            teks.add(judul);
            teks.add(rincian);
            add(nomor, BorderLayout.WEST);
            add(teks, BorderLayout.CENTER);
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(10, 62); // lebar kecil: daftar mengikuti lebar kotaknya, teks panjang dipotong dengan "..."
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Aksi> l, Aksi a, int i, boolean sel, boolean foc) {
            boolean atas = i == 0;
            nomor.setText(atas ? "Terbaru" : "Ke-" + (i + 1));
            nomor.setFont(Tema.fb(13));
            nomor.setForeground(atas ? Tema.UTAMA_GELAP : Tema.REDUP);
            judul.setText(a.judul());
            judul.setFont(Tema.fb(14.5f));
            judul.setForeground(Tema.TEKS);
            rincian.setText(a.rincian());
            rincian.setFont(Tema.f(14));
            rincian.setForeground(Tema.REDUP);
            setOpaque(true);
            setBackground(atas ? Tema.UTAMA_MUDA : (i % 2 == 0 ? Color.WHITE : Tema.BARIS_GANJIL));
            return this;
        }
    }

    HalamanUndo(PanelUtama app) {
        super(app, "Riwayat dan Undo", "Salah tambah, ubah, atau hapus? Batalkan di sini.", "Stack (tumpukan)");

        btnUndo = Ui.tombol("Batalkan Perubahan Terakhir", Ui.UTAMA, KeyEvent.VK_B, "Batalkan perubahan data yang paling baru (Ctrl+Z)", e -> app.batalkan());

        JPanel batalkan = Ui.tumpuk(12, Ui.teks("Yang akan dibatalkan:", 14, false, Tema.REDUP), lblTerakhir, Ui.baris(btnUndo));
        JPanel cara = new JPanel(new BorderLayout());
        cara.setOpaque(false);
        cara.add(Ui.catatan("Bayangkan setumpuk piring: piring yang terakhir diletakkan adalah yang pertama diambil. "
                + "Begitu juga di sini. Setiap kali Anda menambah, mengubah IPK, atau menghapus data, catatannya diletakkan di puncak tumpukan. "
                + "Tombol Batalkan selalu mengambil catatan paling atas, yaitu perubahan yang paling baru.<br><br>"
                + "Perubahan pada antrian layanan tidak dicatat di sini.", 290), BorderLayout.CENTER);
        JPanel kiri = new JPanel(new BorderLayout());
        kiri.setOpaque(false);
        kiri.add(Ui.tumpuk(14, new Ui.Kartu("Batalkan perubahan", batalkan), new Ui.Kartu("Cara kerja tumpukan (Stack)", cara)), BorderLayout.NORTH);

        daftar.setCellRenderer(new Baris());
        daftar.setFixedCellHeight(62);
        daftar.getAccessibleContext().setAccessibleName("Daftar perubahan, yang paling baru di atas");
        JScrollPane sp = Ui.scroll(daftar);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setPreferredSize(new Dimension(420, 360));
        JLabel kosong = Ui.teks("<html><div style='text-align:center'>Belum ada perubahan yang tercatat.<br>Coba tambah, ubah IPK, atau hapus<br>data di halaman Data Mahasiswa,<br>lalu kembali ke sini.</div></html>",
                15, false, Tema.REDUP);
        kosong.setHorizontalAlignment(SwingConstants.CENTER);
        isiDaftar.setOpaque(false);
        isiDaftar.add(sp, "daftar");
        isiDaftar.add(kosong, "kosong");

        JPanel isi = new JPanel(new BorderLayout(14, 0));
        isi.setOpaque(false);
        isi.add(kiri, BorderLayout.WEST);
        isi.add(new Ui.Kartu("Daftar perubahan", isiDaftar), BorderLayout.CENTER);
        isi(isi, true);

        info("Tombol Batalkan selalu membatalkan perubahan yang paling baru, yaitu yang paling atas pada daftar.");
    }

    @Override
    protected JComponent fokusAwal() {
        return btnUndo;
    }

    @Override
    public void segarkan() {
        model.clear();
        for (int i = 0; i < sis.getUndo().size(); i++) {
            model.addElement(sis.getUndo().get(i));
        }
        boolean kosong = model.isEmpty();
        kartuIsi.show(isiDaftar, kosong ? "kosong" : "daftar");
        btnUndo.setEnabled(!kosong);
        lblTerakhir.setHtml(kosong ? "Belum ada perubahan yang bisa dibatalkan." : "<b>" + Ui.esc(sis.getUndo().peek().kalimat()) + "</b>");
    }
}

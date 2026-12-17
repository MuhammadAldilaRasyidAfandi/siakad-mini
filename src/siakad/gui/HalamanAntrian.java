package siakad.gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.border.EmptyBorder;
import siakad.Siakad;
import siakad.model.Mahasiswa;
import siakad.struktur.QueueCircular;

/** Halaman 2: dua loket layanan, masing-masing sebuah queue melingkar berkapasitas 5. */
class HalamanAntrian extends Halaman {
    private static final long serialVersionUID = 1L;

    private final JComboBox<Mahasiswa> pilih = new JComboBox<Mahasiswa>();
    private final JRadioButton r1 = new JRadioButton(Siakad.namaLoket(1), true);
    private final JRadioButton r2 = new JRadioButton(Siakad.namaLoket(2));
    private final Ui.Tombol btnMasuk;
    private final TampilanAntrian[] gambar = new TampilanAntrian[3];
    private final JLabel[] status = new JLabel[3];
    private final Ui.Catatan[] urutan = new Ui.Catatan[3];
    private final Ui.Tombol[] btnLayani = new Ui.Tombol[3];

    HalamanAntrian(PanelUtama app) {
        super(app, "Antrian Layanan", "Ambilkan nomor antrian, lalu panggil yang terdepan.", "Queue melingkar");

        pilih.setPreferredSize(new Dimension(400, 38));
        pilih.setFont(Tema.f(14));
        pilih.getAccessibleContext().setAccessibleName("Pilih mahasiswa");
        pilih.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean foc) {
                super.getListCellRendererComponent(l, v, i, sel, foc);
                if (v instanceof Mahasiswa) {
                    Mahasiswa m = (Mahasiswa) v;
                    int lk = sis.loketMenunggu(m.getNim());
                    setText(m.getNama() + "  -  " + m.getNim() + (lk != 0 ? "   (sedang antri di Loket " + lk + ")" : ""));
                } else {
                    setText("Belum ada mahasiswa");
                }
                putClientProperty("html.disable", Boolean.TRUE);
                setFont(Tema.f(14));
                setBorder(new EmptyBorder(4, 8, 4, 8));
                return this;
            }
        });
        ButtonGroup grup = new ButtonGroup();
        for (JRadioButton r : new JRadioButton[] {r1, r2}) {
            r.setFont(Tema.f(14));
            r.setOpaque(false);
            grup.add(r);
        }
        r1.setMnemonic(KeyEvent.VK_1);
        r2.setMnemonic(KeyEvent.VK_2);
        r1.setToolTipText("Loket Administrasi (Alt+1)");
        r2.setToolTipText("Loket Dosen Wali (Alt+2)");
        btnMasuk = Ui.tombol("Masuk Antrian", Ui.UTAMA, KeyEvent.VK_M, "Masukkan mahasiswa terpilih ke antrian loket yang dipilih", e -> masuk());

        JPanel langkah = Ui.tumpuk(12,
                Ui.baris(Ui.labelBaris("1. Pilih mahasiswa"), pilih),
                Ui.baris(Ui.labelBaris("2. Pilih loket"), r1, r2),
                Ui.baris(Ui.labelBaris("3. Klik tombol"), btnMasuk));

        JPanel cara = new JPanel(new BorderLayout());
        cara.setOpaque(false);
        cara.add(Ui.catatan("Yang datang lebih dulu dilayani lebih dulu (Queue). Setiap loket menyimpan antrian di sebuah array berukuran 5 yang "
                + "dipakai berputar: setelah slot 4, nomor berikutnya kembali ke slot 0, sehingga slot yang sudah kosong dipakai lagi. "
                + "Satu mahasiswa hanya boleh menunggu di satu loket.", 700), BorderLayout.CENTER);

        isi(Ui.tumpuk(14, new Ui.Kartu("Ambil nomor antrian", langkah), kartuLoket(1), kartuLoket(2), new Ui.Kartu("Cara kerja antrian", cara)), true);
        info("Pilih mahasiswa dan loket, lalu klik Masuk Antrian. Klik Layani yang Terdepan untuk memanggil orang yang paling lama menunggu.");
    }

    private JComponent kartuLoket(final int no) {
        status[no] = Ui.teks(" ", 14, true, Tema.REDUP);
        gambar[no] = new TampilanAntrian(sis.getLoket(no));
        urutan[no] = Ui.catatan(" ", 520);
        btnLayani[no] = Ui.tombol("Layani yang Terdepan", Ui.UTAMA, no == 1 ? KeyEvent.VK_L : KeyEvent.VK_Y,
                "Panggil dan layani orang yang paling depan di " + Siakad.namaLoketPendek(no), e -> layani(no));

        JPanel bawah = new JPanel(new BorderLayout(16, 0));
        bawah.setOpaque(false);
        bawah.add(urutan[no], BorderLayout.CENTER);
        JPanel tombol = new JPanel(new BorderLayout());
        tombol.setOpaque(false);
        tombol.add(btnLayani[no], BorderLayout.NORTH);
        bawah.add(tombol, BorderLayout.EAST);

        JPanel isi = new JPanel(new BorderLayout(0, 6));
        isi.setOpaque(false);
        isi.add(status[no], BorderLayout.NORTH);
        isi.add(gambar[no], BorderLayout.CENTER);
        isi.add(bawah, BorderLayout.SOUTH);
        return new Ui.Kartu(Siakad.namaLoket(no), isi);
    }

    @Override
    protected JComponent fokusAwal() {
        return pilih;
    }

    @Override
    public void segarkan() {
        Mahasiswa dulu = (Mahasiswa) pilih.getSelectedItem();
        DefaultComboBoxModel<Mahasiswa> m = new DefaultComboBoxModel<Mahasiswa>();
        int pilihIndeks = 0;
        for (int i = 0; i < sis.getData().size(); i++) {
            Mahasiswa x = sis.getData().get(i);
            m.addElement(x);
            if (dulu != null && x.getNim() == dulu.getNim()) {
                pilihIndeks = i;
            }
        }
        pilih.setModel(m);
        if (m.getSize() > 0) {
            pilih.setSelectedIndex(pilihIndeks);
        }
        btnMasuk.setEnabled(m.getSize() > 0);
        for (int no = 1; no <= 2; no++) {
            QueueCircular<Mahasiswa> q = sis.getLoket(no);
            if (q.isFull()) {
                status[no].setText("PENUH: " + q.size() + " dari " + q.getKapasitas() + " tempat terisi. Layani yang terdepan dulu agar ada tempat kosong.");
                status[no].setForeground(Tema.BAHAYA);
            } else if (q.isEmpty()) {
                status[no].setText("Kosong: belum ada yang menunggu.");
                status[no].setForeground(Tema.REDUP);
            } else {
                status[no].setText("Terisi " + q.size() + " dari " + q.getKapasitas() + " tempat.");
                status[no].setForeground(Tema.REDUP);
            }
            StringBuilder sb = new StringBuilder();
            if (q.isEmpty()) {
                sb.append("Antrian kosong.");
            } else {
                sb.append("<b>Urutan dilayani:</b> ");
                for (int i = 0; i < q.size(); i++) {
                    sb.append(i == 0 ? "" : " &nbsp;&rarr;&nbsp; ").append(i + 1).append(". ").append(Ui.esc(q.get(i).getNama()));
                }
            }
            urutan[no].setHtml(sb.toString());
            gambar[no].repaint();
            btnLayani[no].setEnabled(!q.isEmpty());
        }
        pilih.repaint();
    }

    private void masuk() {
        final Mahasiswa m = (Mahasiswa) pilih.getSelectedItem();
        if (m == null) {
            gagal("Belum ada mahasiswa yang dipilih. Tambahkan data di halaman Data Mahasiswa dulu.");
            return;
        }
        final int no = r1.isSelected() ? 1 : 2;
        jalankan(() -> {
            sis.antri(no, m.getNim());
            berhasil(m.getNama() + " masuk antrian " + Siakad.namaLoketPendek(no) + " di urutan ke-" + sis.getLoket(no).size() + ".");
        });
    }

    private void layani(final int no) {
        jalankan(() -> {
            Mahasiswa m = sis.layani(no);
            QueueCircular<Mahasiswa> q = sis.getLoket(no);
            berhasil(m.getNama() + " selesai dilayani di " + Siakad.namaLoketPendek(no) + ". "
                    + (q.isEmpty() ? "Antrian sekarang kosong." : "Berikutnya: " + q.peekFront().getNama() + "."));
        });
    }
}

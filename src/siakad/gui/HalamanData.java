package siakad.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import siakad.model.Mahasiswa;

/** Halaman 1: daftar mahasiswa (array terurut) dengan pencarian, tambah, ubah IPK, dan hapus. */
class HalamanData extends Halaman {
    private static final long serialVersionUID = 1L;

    /** Dua NIM dipisah tanda minus, "sampai", atau "s/d", mis. 250605110010-250605110030. */
    private static final Pattern RENTANG = Pattern.compile("^(\\d{1,18})\\s*(?:-|sampai|s/d)\\s*(\\d{1,18})$", Pattern.CASE_INSENSITIVE);

    private final DefaultTableModel model = new DefaultTableModel(new String[] {"No", "NIM", "Nama", "Asal", "IPK"}, 0);
    private final JTable tabel = Ui.tabel(model);
    private final Ui.Isian fCari = new Ui.Isian("NIM, nama, atau rentang NIM", 22);
    private final Ui.Tombol btnIpk;
    private final Ui.Tombol btnHapus;
    private final JLabel lblTerpilih = Ui.teks(" ", 14, false, Tema.REDUP);
    private final JLabel lblJumlah = Ui.teks(" ", 14, false, Tema.REDUP);
    private String kataKunci; // null = tampilkan semua
    private transient Mahasiswa[] tampil = new Mahasiswa[0];

    HalamanData(PanelUtama app) {
        super(app, "Data Mahasiswa", "Daftar mahasiswa, selalu terurut menurut NIM.", "Array terurut");

        Ui.Tombol btnCari = Ui.tombol("Cari", Ui.UTAMA, KeyEvent.VK_C, "Cari mahasiswa berdasarkan NIM (angka) atau nama (Enter)", e -> cari());
        Ui.Tombol btnSemua = Ui.tombol("Tampilkan Semua", Ui.SEKUNDER, KeyEvent.VK_S, "Hapus pencarian dan tampilkan semua mahasiswa", e -> tampilkanSemua());
        Ui.Tombol btnTambah = Ui.tombol("+ Tambah Mahasiswa", Ui.UTAMA, KeyEvent.VK_T, "Tambah mahasiswa baru", e -> tambah());
        btnIpk = Ui.tombol("Ubah IPK", Ui.SEKUNDER, KeyEvent.VK_U, "Ubah IPK mahasiswa yang dipilih di tabel", e -> ubahIpk());
        btnHapus = Ui.tombol("Hapus", Ui.BAHAYA, KeyEvent.VK_H, "Hapus mahasiswa yang dipilih di tabel", e -> hapus());
        Ui.Tombol btnContoh = Ui.tombol("Muat Data Contoh", Ui.SEKUNDER, KeyEvent.VK_M, "Tambahkan 15 data contoh yang belum ada", e -> muatContoh());
        fCari.addActionListener(e -> cari());

        JPanel aksi = new JPanel(new BorderLayout());
        aksi.setOpaque(false);
        aksi.add(Ui.baris(btnTambah, btnIpk, btnHapus), BorderLayout.WEST);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        kanan.setOpaque(false);
        kanan.add(btnContoh);
        aksi.add(kanan, BorderLayout.EAST);
        JPanel kontrol = Ui.tumpuk(12, Ui.baris(fCari, btnCari, btnSemua), aksi, Ui.baris(lblTerpilih));

        tabel.getColumnModel().getColumn(0).setMaxWidth(70);
        tabel.getColumnModel().getColumn(0).setCellRenderer(new Ui.Sel(SwingConstants.RIGHT));
        tabel.getColumnModel().getColumn(0).setMinWidth(50);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(170);
        tabel.getColumnModel().getColumn(1).setMinWidth(150);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(280);
        tabel.getColumnModel().getColumn(2).setMinWidth(140);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(190);
        tabel.getColumnModel().getColumn(3).setMinWidth(110);
        tabel.getColumnModel().getColumn(4).setMaxWidth(90);
        tabel.getColumnModel().getColumn(4).setCellRenderer(new Ui.Sel(SwingConstants.RIGHT));
        tabel.getColumnModel().getColumn(0).setHeaderRenderer(new Ui.KepalaTabel(SwingConstants.RIGHT));
        tabel.getColumnModel().getColumn(4).setHeaderRenderer(new Ui.KepalaTabel(SwingConstants.RIGHT));
        tabel.getAccessibleContext().setAccessibleName("Tabel daftar mahasiswa");
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                perbaruiTombol();
            }
        });

        final JPopupMenu menu = new JPopupMenu();
        JMenuItem miIpk = new JMenuItem("Ubah IPK...");
        miIpk.addActionListener(e -> ubahIpk());
        JMenuItem miHapus = new JMenuItem("Hapus...");
        miHapus.addActionListener(e -> hapus());
        menu.add(miIpk);
        menu.add(miHapus);
        tabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && !e.isPopupTrigger() && terpilih() != null) {
                    ubahIpk();
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                popup(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                popup(e);
            }

            private void popup(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int r = tabel.rowAtPoint(e.getPoint());
                    if (r >= 0) {
                        tabel.setRowSelectionInterval(r, r);
                        menu.show(tabel, e.getX(), e.getY());
                    }
                }
            }
        });

        JPanel isiTabel = new JPanel(new BorderLayout(0, 10));
        isiTabel.setOpaque(false);
        JScrollPane spTabel = Ui.scroll(tabel);
        spTabel.setPreferredSize(new Dimension(100, 300));
        isiTabel.add(spTabel, BorderLayout.CENTER);
        isiTabel.add(lblJumlah, BorderLayout.SOUTH);

        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setOpaque(false);
        isi.add(new Ui.Kartu(null, kontrol), BorderLayout.NORTH);
        isi.add(new Ui.Kartu(null, isiTabel), BorderLayout.CENTER);
        isiMengisi(isi);

        info("Klik satu baris di tabel untuk mengubah IPK atau menghapusnya. Untuk mencari, ketik NIM, nama, atau rentang NIM (contoh: 250605110010-250605110030) di kolom pencarian.");
    }

    @Override
    protected JComponent fokusAwal() {
        return fCari;
    }

    private Mahasiswa terpilih() {
        int r = tabel.getSelectedRow();
        return r >= 0 && r < tampil.length ? tampil[r] : null;
    }

    private Mahasiswa[] saring(String q) {
        Matcher r = RENTANG.matcher(q);
        if (r.matches()) { // rentang NIM: dicari lewat binary search tree
            long a = Long.parseLong(r.group(1)), b = Long.parseLong(r.group(2));
            return sis.cariRentang(Math.min(a, b), Math.max(a, b));
        }
        if (q.matches("\\d{1,18}")) { // NIM tepat: binary search pada array terurut
            int i = sis.getData().binarySearch(Long.parseLong(q));
            return i < 0 ? new Mahasiswa[0] : new Mahasiswa[] {sis.getData().get(i)};
        }
        return sis.getData().cariNama(q);
    }

    @Override
    public void segarkan() {
        Mahasiswa dulu = terpilih();
        long nimDulu = dulu == null ? -1 : dulu.getNim();
        tampil = kataKunci == null ? sis.getData().toArray() : saring(kataKunci);
        model.setRowCount(0);
        for (int i = 0; i < tampil.length; i++) {
            Mahasiswa m = tampil[i];
            model.addRow(new Object[] {i + 1, String.valueOf(m.getNim()), m.getNama(), m.getAsal(), String.format(Locale.US, "%.2f", m.getIpk())});
        }
        for (int i = 0; i < tampil.length; i++) {
            if (tampil[i].getNim() == nimDulu) {
                tabel.setRowSelectionInterval(i, i);
                break;
            }
        }
        int total = sis.getData().size();
        if (total == 0) {
            lblJumlah.setText("Belum ada data. Klik \"Tambah Mahasiswa\" atau \"Muat Data Contoh\".");
        } else if (kataKunci == null) {
            lblJumlah.setText("Menampilkan semua " + total + " mahasiswa (kapasitas maksimal " + siakad.Siakad.KAPASITAS + ").");
        } else {
            lblJumlah.setText("Menampilkan " + tampil.length + " hasil pencarian dari " + total + " mahasiswa.");
        }
        perbaruiTombol();
    }

    private void perbaruiTombol() {
        Mahasiswa m = terpilih();
        btnIpk.setEnabled(m != null);
        btnHapus.setEnabled(m != null);
        lblTerpilih.setText(m == null ? "Belum ada baris yang dipilih. Klik satu baris di tabel untuk mengubah IPK atau menghapusnya."
                : "Terpilih: " + m.getNama() + " (NIM " + m.getNim() + ")");
    }

    private void selectNim(long nim) {
        for (int i = 0; i < tampil.length; i++) {
            if (tampil[i].getNim() == nim) {
                tabel.setRowSelectionInterval(i, i);
                tabel.scrollRectToVisible(tabel.getCellRect(i, 0, true));
                return;
            }
        }
    }

    // ------------------------------------------------------------------ aksi

    private void cari() {
        String q = fCari.getText().trim();
        if (q.isEmpty()) {
            tampilkanSemua();
            return;
        }
        Matcher rentang = RENTANG.matcher(q);
        if (rentang.matches()) {
            long a = Long.parseLong(rentang.group(1)), b = Long.parseLong(rentang.group(2));
            kataKunci = q;
            Mahasiswa[] hasil = saring(q);
            int diperiksa = sis.getPohon().getLangkah();
            segarkan();
            String batas = "NIM " + Math.min(a, b) + " sampai " + Math.max(a, b) + (a > b ? " (batas awal dan akhir ditukar karena terbalik)" : "");
            if (hasil.length > 0) {
                berhasil("Ditemukan " + hasil.length + " mahasiswa dengan " + batas + ". Pohon (BST) hanya memeriksa " + diperiksa + " dari "
                        + sis.getData().size() + " node; cabang yang pasti di luar rentang dilewati.");
            } else {
                info("Tidak ada mahasiswa dengan " + batas + ". Pohon memeriksa " + diperiksa + " node. Klik \"Tampilkan Semua\" untuk kembali.");
            }
            return;
        }
        boolean nim = q.matches("\\d+");
        if (nim && q.length() > 18) {
            gagal("NIM terlalu panjang. NIM biasanya terdiri dari 12 angka.");
            return;
        }
        kataKunci = q;
        segarkan();
        int n = tampil.length, total = sis.getData().size();
        if (nim) {
            int[] st = sis.langkahCari(Long.parseLong(q));
            if (n == 1) {
                tabel.setRowSelectionInterval(0, 0);
                berhasil("Ditemukan: " + tampil[0].getNama() + ". Binary search hanya memeriksa " + st[1] + " dari " + total
                        + " data (satu per satu: " + st[0] + "). Pembanding: pohon " + st[2] + " langkah, tabel hash " + st[3] + " langkah.");
            } else {
                info("NIM " + q + " tidak ada di data. Binary search memeriksa " + st[1] + " data sebelum yakin. Klik \"Tampilkan Semua\" untuk kembali.");
            }
        } else if (n > 0) {
            berhasil("Ditemukan " + n + " mahasiswa dengan nama yang mengandung \"" + q + "\". Pencarian nama memeriksa semua " + total
                    + " data satu per satu (linear search).");
        } else {
            info("Tidak ada nama yang mengandung \"" + q + "\". Coba kata lain, atau klik \"Tampilkan Semua\".");
        }
    }

    private void tampilkanSemua() {
        kataKunci = null;
        fCari.setText("");
        segarkan();
        info("Menampilkan semua mahasiswa. Klik satu baris untuk mengubah IPK atau menghapusnya.");
    }

    private void tambah() {
        Mahasiswa m = DialogMahasiswa.tambah(this, sis);
        if (m != null) {
            kataKunci = null;
            fCari.setText("");
            berhasil(m.getNama() + " (NIM " + m.getNim() + ") berhasil ditambahkan, dan otomatis ditempatkan sesuai urutan NIM. "
                    + "Salah input? Klik tombol Batalkan di pojok kanan atas.");
            app.segarkanSemua();
            selectNim(m.getNim());
        }
    }

    private void ubahIpk() {
        Mahasiswa m = terpilih();
        if (m == null) {
            info("Klik satu baris di tabel dulu, lalu klik Ubah IPK.");
            return;
        }
        double lama = m.getIpk();
        if (DialogMahasiswa.ubahIpk(this, sis, m)) {
            berhasil(String.format(Locale.US, "IPK %s diubah dari %.2f menjadi %.2f.", m.getNama(), lama, m.getIpk()));
            app.segarkanSemua();
            selectNim(m.getNim());
        }
    }

    private void hapus() {
        final Mahasiswa m = terpilih();
        if (m == null) {
            info("Klik satu baris di tabel dulu, lalu klik Hapus.");
            return;
        }
        int pilihan = JOptionPane.showOptionDialog(this,
                "<html>Hapus <b>" + Ui.esc(m.getNama()) + "</b> (NIM " + m.getNim() + ") dari data?<br>"
                        + "Anda masih bisa membatalkannya dengan tombol Batalkan.</html>",
                "Hapus mahasiswa", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, new Object[] {"Hapus", "Batal"}, "Batal");
        if (pilihan != 0) {
            return;
        }
        jalankan(() -> {
            sis.hapus(m.getNim());
            berhasil(m.getNama() + " sudah dihapus dari data. Salah hapus? Klik tombol Batalkan di pojok kanan atas.");
        });
    }

    private void muatContoh() {
        jalankan(() -> {
            kataKunci = null;
            fCari.setText("");
            int n = sis.muatDataContoh();
            if (n == 0) {
                info("Data contoh sudah lengkap, tidak ada yang perlu ditambahkan.");
            } else {
                berhasil(n + " data contoh ditambahkan. Riwayat perubahan dikosongkan karena ini bukan perubahan biasa.");
            }
        });
    }
}

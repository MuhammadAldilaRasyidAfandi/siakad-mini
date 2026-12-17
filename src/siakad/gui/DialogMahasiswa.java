package siakad.gui;

import java.awt.Component;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.event.KeyEvent;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import siakad.Siakad;
import siakad.model.Mahasiswa;

/**
 * Jendela isian untuk menambah mahasiswa atau mengubah IPK. Kesalahan isian ditampilkan di dalam
 * jendela ini, tepat di bawah kolom yang bermasalah, sehingga pengguna tidak perlu mengisi ulang dari awal.
 */
class DialogMahasiswa extends JDialog {
    private static final long serialVersionUID = 1L;

    private transient final Siakad sis;
    private transient final Mahasiswa target; // null = menambah mahasiswa baru
    private final Ui.Isian fNim = new Ui.Isian("Contoh: 250605110028", 24);
    private final Ui.Isian fNama = new Ui.Isian("Contoh: Siti Aisyah", 24);
    private final Ui.Isian fAsal = new Ui.Isian("Contoh: Malang", 24);
    private final Ui.Isian fIpk = new Ui.Isian("Contoh: 3.75", 24);
    private final JLabel galat = new JLabel(" ");
    private boolean berhasil;

    /** Menampilkan jendela tambah mahasiswa. Return data yang berhasil disimpan, atau null bila dibatalkan. */
    static Mahasiswa tambah(Component induk, Siakad sis) {
        DialogMahasiswa d = new DialogMahasiswa(induk, sis, null);
        d.setVisible(true);
        return d.berhasil ? d.hasilTambah : null;
    }

    /** Menampilkan jendela ubah IPK. Return true bila IPK berhasil diubah. */
    static boolean ubahIpk(Component induk, Siakad sis, Mahasiswa m) {
        DialogMahasiswa d = new DialogMahasiswa(induk, sis, m);
        d.setVisible(true);
        return d.berhasil;
    }

    private transient Mahasiswa hasilTambah;

    private DialogMahasiswa(Component induk, Siakad sis, Mahasiswa target) {
        super(induk == null ? null : SwingUtilities.getWindowAncestor(induk),
                target == null ? "Tambah Mahasiswa" : "Ubah IPK", Dialog.ModalityType.APPLICATION_MODAL);
        this.sis = sis;
        this.target = target;

        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));
        isi.setBackground(Tema.KARTU);

        isi.add(rata(Ui.teks(target == null ? "Tambah Mahasiswa" : "Ubah IPK", 21, true, Tema.TEKS)));
        isi.add(Box.createVerticalStrut(4));
        isi.add(rata(Ui.teks(target == null ? "Isi semua kolom, lalu klik Simpan."
                : target.getNama() + " (NIM " + target.getNim() + ")", 14, false, Tema.REDUP)));
        isi.add(Box.createVerticalStrut(16));

        if (target == null) {
            tambahKolom(isi, "NIM", "Hanya angka, 6 sampai 15 digit", fNim);
            tambahKolom(isi, "Nama lengkap", null, fNama);
            tambahKolom(isi, "Kota asal", null, fAsal);
            tambahKolom(isi, "IPK", "Antara 0 dan 4. Boleh memakai titik atau koma.", fIpk);
        } else {
            fIpk.setText(String.format(Locale.US, "%.2f", target.getIpk()));
            tambahKolom(isi, "IPK baru", "Antara 0 dan 4. Boleh memakai titik atau koma.", fIpk);
        }

        galat.setForeground(Tema.BAHAYA);
        galat.setFont(Tema.fb(14));
        galat.setAlignmentX(Component.LEFT_ALIGNMENT);
        galat.setVerticalAlignment(JLabel.TOP);
        galat.setPreferredSize(new java.awt.Dimension(380, 46));
        galat.setMinimumSize(new java.awt.Dimension(380, 46));
        isi.add(galat);

        Ui.Tombol batal = Ui.tombol("Batal", Ui.SEKUNDER, KeyEvent.VK_B, "Tutup tanpa menyimpan (Esc)", e -> dispose());
        Ui.Tombol simpan = Ui.tombol("Simpan", Ui.UTAMA, KeyEvent.VK_S, "Simpan (Enter)", e -> simpan());
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        tombol.setOpaque(false);
        tombol.setAlignmentX(Component.LEFT_ALIGNMENT);
        tombol.add(batal);
        tombol.add(simpan);
        isi.add(tombol);

        setContentPane(isi);
        getRootPane().setDefaultButton(null);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        // Enter di kolom mana pun = Simpan
        for (Ui.Isian f : new Ui.Isian[] {fNim, fNama, fAsal, fIpk}) {
            f.addActionListener(e -> simpan());
        }
        pack();
        setResizable(false);
        setLocationRelativeTo(induk);
        (target == null ? fNim : fIpk).requestFocusInWindow();
        if (target != null) {
            fIpk.selectAll();
        }
    }

    private static JComponent rata(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    private void tambahKolom(JPanel isi, String label, String bantuan, Ui.Isian f) {
        JLabel l = Ui.teks(label, 14, true, Tema.TEKS);
        l.setLabelFor(f);
        isi.add(rata(l));
        isi.add(Box.createVerticalStrut(4));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        isi.add(f);
        if (bantuan != null) {
            isi.add(Box.createVerticalStrut(3));
            isi.add(rata(Ui.teks(bantuan, 12.5f, false, Tema.REDUP)));
        }
        isi.add(Box.createVerticalStrut(12));
    }

    // ------------------------------------------------------------------ validasi (dipisah agar mudah diuji)

    static String galatNim(String t) {
        String s = t == null ? "" : t.trim();
        if (s.isEmpty()) {
            return "NIM belum diisi.";
        }
        if (!s.matches("\\d+")) {
            return "NIM hanya boleh berisi angka, tanpa spasi atau tanda baca.";
        }
        if (s.length() < 6 || s.length() > 15) {
            return "NIM harus terdiri dari 6 sampai 15 angka, contohnya 250605110028.";
        }
        return null;
    }

    static String galatNama(String t) {
        String s = t == null ? "" : t.trim();
        if (s.length() < 2) {
            return "Nama belum diisi (minimal 2 huruf).";
        }
        return s.length() > 40 ? "Nama terlalu panjang (maksimal 40 huruf)." : null;
    }

    static String galatAsal(String t) {
        String s = t == null ? "" : t.trim();
        if (s.isEmpty()) {
            return "Kota asal belum diisi, misalnya Malang.";
        }
        return s.length() > 30 ? "Nama kota terlalu panjang (maksimal 30 huruf)." : null;
    }

    static String galatIpk(String t) {
        String pesan = "IPK harus berupa angka antara 0 dan 4, misalnya 3.75 (koma juga boleh).";
        try {
            double v = Double.parseDouble((t == null ? "" : t.trim()).replace(',', '.'));
            return v >= 0 && v <= 4 ? null : pesan;
        } catch (NumberFormatException e) {
            return pesan;
        }
    }

    static double ipk(String t) {
        return Double.parseDouble(t.trim().replace(',', '.'));
    }

    private void tampilGalat(String pesan, JComponent fokus) {
        galat.setText("<html><body width='370'>Belum bisa disimpan: " + pesan + "</body></html>");
        if (fokus != null) {
            fokus.requestFocusInWindow();
            if (fokus instanceof Ui.Isian) {
                ((Ui.Isian) fokus).selectAll();
            }
        }
    }

    private void simpan() {
        if (target == null) {
            String[] pesan = {galatNim(fNim.getText()), galatNama(fNama.getText()), galatAsal(fAsal.getText()), galatIpk(fIpk.getText())};
            JComponent[] kolom = {fNim, fNama, fAsal, fIpk};
            for (int i = 0; i < pesan.length; i++) {
                if (pesan[i] != null) {
                    tampilGalat(pesan[i], kolom[i]);
                    return;
                }
            }
            try {
                Mahasiswa m = new Mahasiswa(Long.parseLong(fNim.getText().trim()), fNama.getText().trim().replaceAll("\\s+", " "),
                        fAsal.getText().trim(), ipk(fIpk.getText()));
                sis.tambah(m);
                hasilTambah = m;
                berhasil = true;
                dispose();
            } catch (IllegalArgumentException | IllegalStateException e) {
                tampilGalat(e.getMessage(), e.getMessage().startsWith("NIM") ? fNim : null);
            }
        } else {
            String pesan = galatIpk(fIpk.getText());
            if (pesan != null) {
                tampilGalat(pesan, fIpk);
                return;
            }
            try {
                sis.ubahIpk(target.getNim(), ipk(fIpk.getText()));
                berhasil = true;
                dispose();
            } catch (IllegalArgumentException | IllegalStateException e) {
                tampilGalat(e.getMessage(), fIpk);
            }
        }
    }
}

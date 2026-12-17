package siakad.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.border.EmptyBorder;
import siakad.Siakad;

/** Jendela utama: judul aplikasi, tombol Batalkan dan Bantuan, serta pintasan keyboard. */
public final class FrameUtama extends JFrame {
    private static final long serialVersionUID = 1L;

    private transient final Siakad sis;
    private final PanelUtama panel;
    private final Ui.Tombol btnUndo;

    public FrameUtama(Siakad sis) {
        super("SIAKAD Mini - Sistem Informasi Akademik");
        this.sis = sis;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        panel = new PanelUtama(sis);

        btnUndo = Ui.tombol("Batalkan", Ui.SEKUNDER, 0, "Batalkan perubahan data terakhir (Ctrl+Z)", e -> panel.batalkan());
        Ui.Tombol btnBantuan = Ui.tombol("Bantuan (F1)", Ui.SEKUNDER, 0, "Buka panduan cara memakai aplikasi (F1)", e -> DialogBantuan.tampil(this));

        JLabel judul = Ui.teks("SIAKAD Mini", 23, true, Color.WHITE);
        JLabel sub = Ui.teks("Sistem Informasi Akademik sederhana untuk mengelola data dan antrian mahasiswa", 13.5f, false, new Color(0xCDE7E0));
        JPanel teks = new JPanel(new BorderLayout(0, 1));
        teks.setOpaque(false);
        teks.add(judul, BorderLayout.NORTH);
        teks.add(sub, BorderLayout.SOUTH);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        tombol.setOpaque(false);
        tombol.add(btnUndo);
        tombol.add(btnBantuan);
        JPanel kepala = new JPanel(new BorderLayout(16, 0));
        kepala.setBackground(Tema.UTAMA_GELAP);
        kepala.setBorder(new EmptyBorder(14, 26, 14, 20));
        kepala.add(teks, BorderLayout.CENTER);
        kepala.add(tombol, BorderLayout.EAST);

        JPanel isi = new JPanel(new BorderLayout());
        isi.add(kepala, BorderLayout.NORTH);
        isi.add(panel, BorderLayout.CENTER);
        setContentPane(isi);

        pasangPintasan();
        panel.setSesudahSegar(this::perbaruiUndo);

        Dimension layar = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(1280, layar.width - 40), Math.min(860, layar.height - 60));
        setMinimumSize(new Dimension(Math.min(960, layar.width - 40), Math.min(620, layar.height - 60)));
        setLocationRelativeTo(null);
    }

    private void perbaruiUndo() {
        boolean ada = !sis.getUndo().isEmpty();
        btnUndo.setEnabled(ada);
        btnUndo.setToolTipText(ada ? "Batalkan: " + sis.getUndo().peek().kalimat() + " (Ctrl+Z)" : "Belum ada perubahan yang bisa dibatalkan");
        btnUndo.repaint();
    }

    private void pasangPintasan() {
        JComponent root = getRootPane();
        InputMap im = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        // Ctrl pada Windows/Linux, Command pada macOS
        int ctrl = System.getProperty("os.name", "").toLowerCase().contains("mac") ? InputEvent.META_DOWN_MASK : InputEvent.CTRL_DOWN_MASK;
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, ctrl), "undo");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0), "bantuan");
        root.getActionMap().put("undo", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                panel.batalkan();
            }
        });
        root.getActionMap().put("bantuan", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                DialogBantuan.tampil(FrameUtama.this);
            }
        });
        for (int i = 0; i < PanelUtama.JUDUL.length; i++) {
            final int no = i;
            String kunci = "halaman" + i;
            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, ctrl), kunci);
            root.getActionMap().put(kunci, new AbstractAction() {
                private static final long serialVersionUID = 1L;

                @Override
                public void actionPerformed(ActionEvent e) {
                    panel.buka(no);
                }
            });
        }
    }
}

package siakad;

import java.awt.GraphicsEnvironment;
import javax.swing.SwingUtilities;
import siakad.gui.FrameUtama;
import siakad.gui.TemaAplikasi;

/** Titik masuk aplikasi SIAKAD Mini. Jalankan kelas ini. */
public class Main {
    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("SIAKAD Mini memerlukan layar grafis, sehingga tidak bisa dijalankan pada mode tanpa layar (headless).");
            return;
        }
        SwingUtilities.invokeLater(() -> {
            TemaAplikasi.pasang();
            new FrameUtama(new Siakad(true)).setVisible(true);
        });
    }
}

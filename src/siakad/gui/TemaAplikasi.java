package siakad.gui;

/** Pintu publik untuk memasang tema; kelas Tema sendiri hanya dipakai di dalam paket gui. */
public final class TemaAplikasi {
    private TemaAplikasi() {}

    public static void pasang() {
        Tema.pasang();
    }
}

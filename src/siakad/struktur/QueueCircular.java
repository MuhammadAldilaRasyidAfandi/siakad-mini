package siakad.struktur;

/**
 * Queue berbasis array melingkar / circular (Praktikum 3). Bersifat FIFO.
 * Indeks front dan rear kembali ke 0 ketika melewati ujung array (wrap around).
 */
public class QueueCircular<T> {

    private final int maxSize;
    private final Object[] queArray;
    private int front;
    private int rear;
    private int nItems;

    public QueueCircular(int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("Kapasitas antrian harus positif.");
        }
        maxSize = size;
        queArray = new Object[maxSize];
        front = 0;
        rear = -1;
        nItems = 0;
    }
    public void insert(T value) {
        if (isFull()) {
            throw new IllegalStateException("Antrian penuh");
        }
        if (rear == maxSize - 1) {
            rear = -1;
        }
        queArray[++rear] = value;
        nItems++;
    }
    @SuppressWarnings("unchecked")
    public T remove() {
        if (isEmpty()) {
            throw new IllegalStateException("Antrian kosong");
        }
        T temp = (T) queArray[front];
        queArray[front++] = null;
        if (front == maxSize) {
            front = 0;
        }
        nItems--;
        return temp;
    }
    @SuppressWarnings("unchecked")
    public T peekFront() {
        if (isEmpty()) {
            throw new IllegalStateException("Antrian kosong");
        }
        return (T) queArray[front];
    }
    public boolean isEmpty() {
        return nItems == 0;
    }
    public boolean isFull() {
        return nItems == maxSize;
    }
    public int size() {
        return nItems;
    }
    @SuppressWarnings("unchecked")
    public T get(int index) {
        if (index < 0 || index >= nItems) {
            throw new IndexOutOfBoundsException("Indeks " + index);
        }
        return (T) queArray[(front + index) % maxSize];
    }

    public int getKapasitas() {
        return maxSize;
    }

    /** Indeks sel array yang berisi item terdepan (sel berikutnya yang akan dikeluarkan). */
    public int indeksDepan() {
        return front;
    }

    /** Indeks sel array tempat item terakhir disisipkan (-1 jika belum pernah ada penyisipan). */
    public int indeksBelakang() {
        return rear;
    }

    /** Isi sel array ke-i apa adanya (null jika kosong); dipakai untuk menggambar isi array melingkar. */
    @SuppressWarnings("unchecked")
    public T isiSel(int i) {
        if (i < 0 || i >= maxSize) {
            throw new IndexOutOfBoundsException("Sel " + i);
        }
        return (T) queArray[i];
    }
}

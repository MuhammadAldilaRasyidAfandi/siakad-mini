package siakad.struktur;

/** Stack berbasis linked list (Praktikum 4): ukuran tidak dibatasi. */
public class StackLinked<T> {

    private static class Link<E> {
        final E data;
        Link<E> next;

        Link(E data) {
            this.data = data;
        }
    }

    private Link<T> top;
    private int n;

    public void push(T item) {
        Link<T> newLink = new Link<T>(item);
        newLink.next = top;
        top = newLink;
        n++;
    }

    public T pop() {
        if (top == null) {
            throw new IllegalStateException("Stack kosong");
        }
        T item = top.data;
        top = top.next;
        n--;
        return item;
    }

    public T peek() {
        if (top == null) {
            throw new IllegalStateException("Stack kosong");
        }
        return top.data;
    }

    public boolean isEmpty() {
        return top == null;
    }

    public int size() {
        return n;
    }

    /** Elemen ke-i dihitung dari puncak stack (0 = puncak). */
    public T get(int i) {
        if (i < 0 || i >= n) {
            throw new IndexOutOfBoundsException("Indeks " + i);
        }
        Link<T> current = top;
        for (int k = 0; k < i; k++) {
            current = current.next;
        }
        return current.data;
    }
}

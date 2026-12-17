package siakad.struktur;

import siakad.model.Mahasiswa;

/**
 * Binary search tree dengan kunci NIM (Praktikum 7).
 * Operasi: find, insert (tanpa duplikat), delete (3 kasus), traverse preorder / inorder /
 * postorder, nilai minimum dan maksimum, serta tampilan pohon.
 */
public class BinaryTree {

    public static final int PREORDER = 1;
    public static final int INORDER = 2;
    public static final int POSTORDER = 3;

    private static class Node {
        final Mahasiswa data;
        Node leftChild;
        Node rightChild;

        Node(Mahasiswa data) {
            this.data = data;
        }

        long key() {
            return data.getNim();
        }
    }

    /** Salinan hanya-baca satu simpul pohon, dipakai antarmuka grafis untuk menggambar pohon. */
    public static final class Simpul {
        public final Mahasiswa data;
        public final Simpul kiri;
        public final Simpul kanan;

        Simpul(Mahasiswa data, Simpul kiri, Simpul kanan) {
            this.data = data;
            this.kiri = kiri;
            this.kanan = kanan;
        }
    }

    private Node root;
    private int n;
    private int langkah; // jumlah node yang dikunjungi pada find terakhir

    public boolean isEmpty() {
        return root == null;
    }

    public int size() {
        return n;
    }

    public int getLangkah() {
        return langkah;
    }

    public Mahasiswa find(long key) {
        langkah = 0;
        Node current = root;
        while (current != null) {
            langkah++;
            if (key == current.key()) {
                return current.data;
            }
            current = key < current.key() ? current.leftChild : current.rightChild;
        }
        return null;
    }

    /** Menyisipkan data. Return false jika NIM sudah ada (tidak boleh ada duplicate key). */
    public boolean insert(Mahasiswa m) {
        Node newNode = new Node(m);
        if (root == null) {
            root = newNode;
            n++;
            return true;
        }
        Node current = root;
        Node parent;
        while (true) {
            parent = current;
            if (m.getNim() == current.key()) {
                return false;
            }
            if (m.getNim() < current.key()) {
                current = current.leftChild;
                if (current == null) {
                    parent.leftChild = newNode;
                    n++;
                    return true;
                }
            } else {
                current = current.rightChild;
                if (current == null) {
                    parent.rightChild = newNode;
                    n++;
                    return true;
                }
            }
        }
    }

    /** Menghapus node ber-NIM key. Menangani kasus leaf, satu child, dan dua children (successor). */
    public boolean delete(long key) {
        Node current = root;
        Node parent = root;
        boolean isLeftChild = true;
        while (current != null && current.key() != key) {
            parent = current;
            if (key < current.key()) {
                isLeftChild = true;
                current = current.leftChild;
            } else {
                isLeftChild = false;
                current = current.rightChild;
            }
        }
        if (current == null) {
            return false;
        }
        if (current.leftChild == null && current.rightChild == null) {          // kasus 1: leaf
            if (current == root) {
                root = null;
            } else if (isLeftChild) {
                parent.leftChild = null;
            } else {
                parent.rightChild = null;
            }
        } else if (current.rightChild == null) {                               // kasus 2: hanya child kiri
            if (current == root) {
                root = current.leftChild;
            } else if (isLeftChild) {
                parent.leftChild = current.leftChild;
            } else {
                parent.rightChild = current.leftChild;
            }
        } else if (current.leftChild == null) {                                // kasus 2: hanya child kanan
            if (current == root) {
                root = current.rightChild;
            } else if (isLeftChild) {
                parent.leftChild = current.rightChild;
            } else {
                parent.rightChild = current.rightChild;
            }
        } else {                                                               // kasus 3: dua children
            Node successor = getSuccessor(current);
            if (current == root) {
                root = successor;
            } else if (isLeftChild) {
                parent.leftChild = successor;
            } else {
                parent.rightChild = successor;
            }
            successor.leftChild = current.leftChild;
        }
        n--;
        return true;
    }

    private Node getSuccessor(Node delNode) {
        Node successorParent = delNode;
        Node successor = delNode;
        Node current = delNode.rightChild;
        while (current != null) {
            successorParent = successor;
            successor = current;
            current = current.leftChild;
        }
        if (successor != delNode.rightChild) {
            successorParent.leftChild = successor.rightChild;
            successor.rightChild = delNode.rightChild;
        }
        return successor;
    }

    public Mahasiswa min() {
        Node current = root;
        if (current == null) {
            return null;
        }
        while (current.leftChild != null) {
            current = current.leftChild;
        }
        return current.data;
    }

    public Mahasiswa max() {
        Node current = root;
        if (current == null) {
            return null;
        }
        while (current.rightChild != null) {
            current = current.rightChild;
        }
        return current.data;
    }

    public int height() {
        return height(root);
    }

    private int height(Node node) {
        if (node == null) {
            return 0;
        }
        return 1 + Math.max(height(node.leftChild), height(node.rightChild));
    }

    /** Hasil traversal (PREORDER / INORDER / POSTORDER) dalam bentuk array berisi n data. */
    public Mahasiswa[] traverse(int jenis) {
        Mahasiswa[] hasil = new Mahasiswa[n];
        int[] indeks = {0};
        switch (jenis) {
            case PREORDER:
                preOrder(root, hasil, indeks);
                break;
            case INORDER:
                inOrder(root, hasil, indeks);
                break;
            case POSTORDER:
                postOrder(root, hasil, indeks);
                break;
            default:
                throw new IllegalArgumentException("Jenis traversal tidak dikenal: " + jenis);
        }
        return hasil;
    }

    /**
     * Mencari semua mahasiswa dengan NIM di antara dari dan sampai (keduanya termasuk), terurut naik.
     * Cabang yang pasti berada di luar rentang dilewati, jadi hanya sebagian node yang diperiksa:
     * cukup O(h + k) untuk k hasil. getLangkah() memberi jumlah node yang diperiksa.
     */
    public Mahasiswa[] cariRentang(long dari, long sampai) {
        langkah = 0;
        Mahasiswa[] sementara = new Mahasiswa[n];
        int[] jumlah = {0};
        if (dari <= sampai) {
            rentang(root, dari, sampai, sementara, jumlah);
        }
        Mahasiswa[] hasil = new Mahasiswa[jumlah[0]];
        for (int i = 0; i < hasil.length; i++) {
            hasil[i] = sementara[i];
        }
        return hasil;
    }

    private void rentang(Node node, long dari, long sampai, Mahasiswa[] out, int[] jumlah) {
        if (node == null) {
            return;
        }
        langkah++;
        long k = node.key();
        if (dari < k) {
            rentang(node.leftChild, dari, sampai, out, jumlah); // cabang kiri hanya berisi NIM < k
        }
        if (dari <= k && k <= sampai) {
            out[jumlah[0]++] = node.data;
        }
        if (sampai > k) {
            rentang(node.rightChild, dari, sampai, out, jumlah); // cabang kanan hanya berisi NIM > k
        }
    }

    private void preOrder(Node localRoot, Mahasiswa[] out, int[] indeks) {
        if (localRoot != null) {
            out[indeks[0]++] = localRoot.data;
            preOrder(localRoot.leftChild, out, indeks);
            preOrder(localRoot.rightChild, out, indeks);
        }
    }

    private void inOrder(Node localRoot, Mahasiswa[] out, int[] indeks) {
        if (localRoot != null) {
            inOrder(localRoot.leftChild, out, indeks);
            out[indeks[0]++] = localRoot.data;
            inOrder(localRoot.rightChild, out, indeks);
        }
    }

    private void postOrder(Node localRoot, Mahasiswa[] out, int[] indeks) {
        if (localRoot != null) {
            postOrder(localRoot.leftChild, out, indeks);
            postOrder(localRoot.rightChild, out, indeks);
            out[indeks[0]++] = localRoot.data;
        }
    }

    /** Salinan seluruh pohon (null jika kosong); perubahan pohon sesudahnya tidak memengaruhi salinan. */
    public Simpul lihatAkar() {
        return salin(root);
    }

    private Simpul salin(Node node) {
        return node == null ? null : new Simpul(node.data, salin(node.leftChild), salin(node.rightChild));
    }

    /** NIM node yang dikunjungi (berurutan dari root) saat mencari key; node terakhir adalah hasil find. */
    public long[] jalur(long key) {
        long[] sementara = new long[Math.max(1, height())];
        int k = 0;
        Node current = root;
        while (current != null) {
            sementara[k++] = current.key();
            if (key == current.key()) {
                break;
            }
            current = key < current.key() ? current.leftChild : current.rightChild;
        }
        long[] hasil = new long[k];
        for (int i = 0; i < k; i++) {
            hasil[i] = sementara[i];
        }
        return hasil;
    }

    /** Penjelasan langkah pencarian dalam bahasa sehari-hari: node yang dikunjungi dan arah yang dipilih. */
    public String telusuri(long key) {
        if (root == null) {
            return "Pohon masih kosong, jadi tidak ada yang bisa dicari.\n";
        }
        StringBuilder sb = new StringBuilder();
        Node current = root;
        int ke = 0;
        while (current != null) {
            ke++;
            sb.append(ke).append(". ").append(ke == 1 ? "Mulai dari akar: " : "Periksa ").append(current.key())
                    .append(" (").append(current.data.getNama()).append(")");
            if (key == current.key()) {
                sb.append(". NIM sama, DITEMUKAN.\n");
                return sb.toString();
            }
            if (key < current.key()) {
                sb.append(". NIM yang dicari lebih kecil, belok ke kiri.\n");
                current = current.leftChild;
            } else {
                sb.append(". NIM yang dicari lebih besar, belok ke kanan.\n");
                current = current.rightChild;
            }
        }
        sb.append("Jalan buntu (tidak ada cabang lagi), jadi NIM ini tidak ada di pohon.\n");
        return sb.toString();
    }
}

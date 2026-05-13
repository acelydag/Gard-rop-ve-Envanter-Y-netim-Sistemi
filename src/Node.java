public class Node {
    Product product; // düğümün tuttuğu ürün verileri
    Node left;       // kücük id
    Node right;     // büyük id

    public Node(Product product) {
        this.product = product;
        left = null;
        right = null;
    }
    public Node next;//tek düğüm yapısından hash de elde ettikkk
}
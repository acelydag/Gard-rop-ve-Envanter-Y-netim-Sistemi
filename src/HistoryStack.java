import java.util.EmptyStackException;

public class HistoryStack {
    private Node top; // Yığının en üstündeki eleman

    public HistoryStack() {
        this.top = null;
    }

    // yığının en üstüne işlem ekle
    public void push(Product product) {
        Node newNode = new Node(product);
        newNode.next = top;
        top = newNode;
    }

    //son işlemi geri al
    public Product pop() {
        if (top == null) throw new EmptyStackException();
        Product product = top.product;
        //garbage collectorr
        top = top.next;
        return product;
    }

    // geçmişi listele
    public void displayHistory() {
        Node temp = top;
        System.out.println("--- İşlem Geçmişi (Son Yapılan En Üstte) ---");
        while (temp != null) {
            System.out.println("İşlem: " + temp.product.getName());
            temp = temp.next;
        }
    }
}
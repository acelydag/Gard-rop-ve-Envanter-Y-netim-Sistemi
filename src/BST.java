public class BST {
    Node root;

    public void insert(Product product) {
        if (root == null) {
            root = new Node(product);
            return;
        }
        Node current = root;
        Node parent = null;
        while (true) { //sonsuz döngüyle doğru boşluk bulmaca
            parent = current;
            if (product.getId() < current.product.getId()) {
                current = current.left;
                if (current == null) {
                    parent.left = new Node(product);
                    return;
                } //zaten yeni ürünün idsi hep büyük oluyor
                  // o yüzden hep sağa atıyor
            } else if (product.getId() > current.product.getId()) {
                current = current.right;
                if (current == null) {
                    parent.right = new Node(product);
                    return;
                }
            } else{
                return; // aynı id varsa eklemee
            }
        }
    }

    public Product search(int id) {
        Node current = root;
        while (current != null) { //agacın sonuna kadar ara
            if (current.product.getId() == id)//bulduk
                return current.product;
            if (id < current.product.getId()) //aradıgımız<bulunduğumuz sola git
                current = current.left;
            else                              //aradığımız>bulundugumuz sağa git
                current = current.right;
        }
        return null; //yoksa da bos döndürelim
    }
}
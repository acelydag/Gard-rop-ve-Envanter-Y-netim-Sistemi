public class MyHashTable {
    private int size = 100; // Tablo boyutu
    private Node[] table;   // Her hücrede bir bağlı liste (Node) tutacağız

    public MyHashTable() {
        table = new Node[size];
    }

    //IDyi tablo boyutuna böler
    private int hash(int key) {
        return key % size;
    }

    //Veri Ekleme İşlemi
    public void put(Product product) {
        int index = hash(product.getId());
        Node newNode = new Node(product);

        if (table[index] == null) {
            table[index] = newNode;
        } else {
            // Zincirleme yöntemle sona ekle
            Node temp = table[index];
            while (temp.next != null) {
                temp = temp.next;
            }
            temp.next = newNode;
        }
    }

    //Anahtar-Değer ile Hızlı Erişim
    public Product get(int id) {
        int index = hash(id);
        Node temp = table[index];

        while (temp != null) {
            if (temp.product.getId() == id) {
                return temp.product;
            }
            temp = temp.next;
        }
        return null; // Ürün bulunamadı
    }
}
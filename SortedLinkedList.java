// Frekansa gore kucukten buyuge sirali bagli liste
public class SortedLinkedList {

    HuffmanNode head;
    int size;

    // Dugumu sirayi bozmadan ekler.
    // Esit frekansli dugumler varsa yeni dugum onlarin sonuna eklenir.
    public void insert(HuffmanNode node) {
        if (head == null || node.frequency < head.frequency) {
            node.next = head;
            head = node;
        } else {
            HuffmanNode current = head;
            while (current.next != null && current.next.frequency <= node.frequency) {
                current = current.next;
            }
            node.next = current.next;
            current.next = node;
        }
        size++;
    }

    // Listenin basindaki (en kucuk frekansli) dugumu cikarir
    public HuffmanNode removeFirst() {
        if (head == null) {
            return null;
        }
        HuffmanNode first = head;
        head = head.next;
        first.next = null;
        size--;
        return first;
    }

    public int getSize() {
        return size;
    }

    public void print() {
        HuffmanNode current = head;
        while (current != null) {
            System.out.print("[" + Huffman.showChar(current.character) + " : " + current.frequency + "] ");
            current = current.next;
        }
        System.out.println();
    }
}

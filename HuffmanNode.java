// Huffman agacinin dugumu.
// next alani sayesinde ayni dugum sirali bagli listede de tutulabiliyor.
public class HuffmanNode {

    char character;
    int frequency;
    HuffmanNode left;
    HuffmanNode right;
    HuffmanNode next;

    // Yaprak dugum (bir karakter ve frekansi)
    public HuffmanNode(char character, int frequency) {
        this.character = character;
        this.frequency = frequency;
    }

    // Ic dugum (iki dugumun birlesmesi)
    public HuffmanNode(int frequency, HuffmanNode left, HuffmanNode right) {
        this.frequency = frequency;
        this.left = left;
        this.right = right;
    }

    public boolean isLeaf() {
        return left == null && right == null;
    }
}

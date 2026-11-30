import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

public class Huffman {

    public static void main(String[] args) throws IOException {
        // 1. letter.txt dosyasindaki karakterlerin frekanslarini bul
        String letterText = readFile("letter.txt");
        if (letterText.length() == 0) {
            System.out.println("letter.txt bos, Huffman agaci olusturulamaz.");
            return;
        }
        int[] frequencies = countFrequencies(letterText);

        // 2. Karakterleri frekanslarina gore sirali bagli listeye ekle
        SortedLinkedList list = createList(frequencies);
        System.out.println("Sirali bagli liste (karakter : frekans):");
        list.print();
        System.out.println();

        // 3. Huffman agacini olustur
        HuffmanNode root = buildTree(list);

        // 4. Her karakterin kodunu bul ve ekrana yazdir
        String[] codes = new String[65536];
        if (root.isLeaf()) {
            // Tek farkli karakter varsa kod bos kalmasin diye 0 verilir
            codes[root.character] = "0";
        } else {
            findCodes(root, "", codes);
        }
        printCodes(frequencies, codes);

        // 5. source.txt dosyasini kodla ve encoded.txt dosyasina yaz
        String sourceText = readFile("source.txt");
        String encodedText = encode(sourceText, codes);
        writeFile("encoded.txt", encodedText);
        System.out.println("source.txt kodlandi ve encoded.txt dosyasina yazildi.");

        // 6. encoded.txt dosyasini coz ve decoded.txt dosyasina yaz
        String encodedFromFile = readFile("encoded.txt");
        String decodedText = decode(encodedFromFile, root);
        writeFile("decoded.txt", decodedText);
        System.out.println("encoded.txt cozuldu ve decoded.txt dosyasina yazildi.");
    }

    // Dosyayi UTF-8 olarak karakter karakter okur, satir sonlari korunur
    public static String readFile(String fileName) throws IOException {
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(fileName), "UTF-8"));
        StringBuilder text = new StringBuilder();
        int c;
        while ((c = reader.read()) != -1) {
            text.append((char) c);
        }
        reader.close();
        return text.toString();
    }

    public static void writeFile(String fileName, String text) throws IOException {
        BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(fileName), "UTF-8"));
        writer.write(text);
        writer.close();
    }

    // Dizinin indeksi karakterin kendisi, degeri ise kac kez gectigi
    public static int[] countFrequencies(String text) {
        int[] frequencies = new int[65536];
        for (int i = 0; i < text.length(); i++) {
            frequencies[text.charAt(i)]++;
        }
        return frequencies;
    }

    public static SortedLinkedList createList(int[] frequencies) {
        SortedLinkedList list = new SortedLinkedList();
        for (int i = 0; i < frequencies.length; i++) {
            if (frequencies[i] > 0) {
                list.insert(new HuffmanNode((char) i, frequencies[i]));
            }
        }
        return list;
    }

    // En kucuk iki dugum listeden alinip birlestirilir ve yeni dugum
    // tekrar listeye eklenir. Listede tek dugum kalinca o dugum agacin kokudur.
    public static HuffmanNode buildTree(SortedLinkedList list) {
        while (list.getSize() > 1) {
            HuffmanNode first = list.removeFirst();
            HuffmanNode second = list.removeFirst();
            HuffmanNode parent = new HuffmanNode(first.frequency + second.frequency, first, second);
            list.insert(parent);
        }
        return list.removeFirst();
    }

    // Sola giderken 0, saga giderken 1 eklenir. Yapraga gelince kod bulunmus olur.
    public static void findCodes(HuffmanNode node, String code, String[] codes) {
        if (node.isLeaf()) {
            codes[node.character] = code;
            return;
        }
        findCodes(node.left, code + "0", codes);
        findCodes(node.right, code + "1", codes);
    }

    public static void printCodes(int[] frequencies, String[] codes) {
        System.out.println("Karakter\tFrekans\tKod");
        for (int i = 0; i < codes.length; i++) {
            if (codes[i] != null) {
                System.out.println(showChar((char) i) + "\t\t" + frequencies[i] + "\t" + codes[i]);
            }
        }
        System.out.println();
    }

    // Bosluk ve satir sonu gibi gorunmeyen karakterleri ekranda okunabilir yazar
    public static String showChar(char c) {
        if (c == ' ') {
            return "' '";
        } else if (c == '\n') {
            return "\\n";
        } else if (c == '\r') {
            return "\\r";
        } else if (c == '\t') {
            return "\\t";
        }
        return "" + c;
    }

    public static String encode(String text, String[] codes) {
        StringBuilder encoded = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (codes[c] == null) {
                System.out.println("Hata: '" + showChar(c) + "' karakteri Huffman agacinda yok. Islem durduruldu.");
                System.exit(1);
            }
            encoded.append(codes[c]);
        }
        return encoded.toString();
    }

    // Kokten baslanir, 0 gelirse sola, 1 gelirse saga gidilir.
    // Yapraga ulasinca karakter yazilir ve tekrar koke donulur.
    public static String decode(String encoded, HuffmanNode root) {
        StringBuilder decoded = new StringBuilder();

        // Tek karakterli agacta her 0 o karakteri temsil eder
        if (root.isLeaf()) {
            for (int i = 0; i < encoded.length(); i++) {
                decoded.append(root.character);
            }
            return decoded.toString();
        }

        HuffmanNode current = root;
        for (int i = 0; i < encoded.length(); i++) {
            if (encoded.charAt(i) == '0') {
                current = current.left;
            } else {
                current = current.right;
            }

            if (current.isLeaf()) {
                decoded.append(current.character);
                current = root;
            }
        }
        return decoded.toString();
    }
}

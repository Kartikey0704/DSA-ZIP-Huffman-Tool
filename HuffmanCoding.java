package zipinjava;
import java.io.*;
import java.util.*;

public class HuffmanCoding {

    // Node class for Huffman tree
    static class Node implements Comparable<Node> {
        char ch;
        int freq;
        Node left, right;

        Node(char ch, int freq) {
            this.ch = ch;
            this.freq = freq;
        }

        Node(char ch, int freq, Node left, Node right) {
            this.ch = ch;
            this.freq = freq;
            this.left = left;
            this.right = right;
        }

        @Override
        public int compareTo(Node other) {
            return Integer.compare(this.freq, other.freq);
        }
    }

    private static Map<Character, String> huffmanCodeMap = new HashMap<>();

    // Generate Huffman Codes
    private static void generateCodes(Node root, String code) {
        if (root == null) return;

        if (root.left == null && root.right == null) {
            huffmanCodeMap.put(root.ch, code);
        }

        generateCodes(root.left, code + "0");
        generateCodes(root.right, code + "1");
    }

    // Compress text file
    public static void compress(String inputFile, String outputFile) throws IOException {
        String text = readFile(inputFile);

        // Frequency Map
        Map<Character, Integer> freqMap = new HashMap<>();
        for (char ch : text.toCharArray()) {
            freqMap.put(ch, freqMap.getOrDefault(ch, 0) + 1);
        }

        // Priority Queue
        PriorityQueue<Node> pq = new PriorityQueue<>();
        for (Map.Entry<Character, Integer> entry : freqMap.entrySet()) {
            pq.add(new Node(entry.getKey(), entry.getValue()));
        }

        // Build Huffman Tree
        while (pq.size() > 1) {
            Node left = pq.poll();
            Node right = pq.poll();
            pq.add(new Node('\0', left.freq + right.freq, left, right));
        }

        Node root = pq.peek();
        generateCodes(root, "");

        // Encode text
        StringBuilder encodedText = new StringBuilder();
        for (char ch : text.toCharArray()) {
            encodedText.append(huffmanCodeMap.get(ch));
        }

        // Write compressed binary file
        writeCompressedFile(encodedText.toString(), outputFile, freqMap);
    }

    // Decompress binary file
    public static void decompress(String inputFile, String outputFile) throws IOException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(inputFile))) {
            @SuppressWarnings("unchecked")
            Map<Character, Integer> freqMap = (Map<Character, Integer>) ois.readObject();
            String encodedText = (String) ois.readObject();

            // Rebuild Huffman Tree
            PriorityQueue<Node> pq = new PriorityQueue<>();
            for (Map.Entry<Character, Integer> entry : freqMap.entrySet()) {
                pq.add(new Node(entry.getKey(), entry.getValue()));
            }

            while (pq.size() > 1) {
                Node left = pq.poll();
                Node right = pq.poll();
                pq.add(new Node('\0', left.freq + right.freq, left, right));
            }

            Node root = pq.peek();

            // Decode text
            StringBuilder decodedText = new StringBuilder();
            Node current = root;
            for (char bit : encodedText.toCharArray()) {
                current = (bit == '0') ? current.left : current.right;
                if (current.left == null && current.right == null) {
                    decodedText.append(current.ch);
                    current = root;
                }
            }

            // Write to file
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {
                writer.write(decodedText.toString());
            }

        } catch (ClassNotFoundException e) {
            throw new IOException("Error during decompression", e);
        }
    }

    // Read file into string
    private static String readFile(String filename) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }

    // Write compressed file (includes frequency map for decompression)
    private static void writeCompressedFile(String encodedText, String outputFile, Map<Character, Integer> freqMap)
            throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(outputFile))) {
            oos.writeObject(freqMap);
            oos.writeObject(encodedText);
        }
    }

    // Main method for CLI
    public static void main(String[] args) {
        if (args.length < 3) {
            System.out.println("Usage:");
            System.out.println("  Compress: java HuffmanCoding compress <input.txt> <output.bin>");
            System.out.println("  Decompress: java HuffmanCoding decompress <input.bin> <output.txt>");
            return;
        }

        String command = args[0];
        String inputFile = args[1];
        String outputFile = args[2];

        try {
            if ("compress".equalsIgnoreCase(command)) {
                compress(inputFile, outputFile);
                System.out.println("File compressed successfully.");
            } else if ("decompress".equalsIgnoreCase(command)) {
                decompress(inputFile, outputFile);
                System.out.println("File decompressed successfully.");
            } else {
                System.out.println("Unknown command: " + command);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

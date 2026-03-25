import java.io.IOException;
import java.net.InetAddress;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Arrays;

public class Main {

    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage:");
            System.out.println("  props <filename>");
            System.out.println("  dns <domain>");
            System.out.println("  compare <file1> <file2>");
            return;
        }

        String command = args[0];

        try {
            switch (command) {
                case "props":
                    showFileProperties(args[1]);
                    break;
                case "dns":
                    dnsLookup(args[1]);
                    break;
                case "compare":
                    if (args.length < 3) {
                        System.out.println("Usage: compare <file1> <file2>");
                    } else {
                        compareFiles(args[1], args[2]);
                    }
                    break;
                default:
                    System.out.println("Unknown command: " + command);
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    private static void showFileProperties(String filename) throws IOException {
        Path path = Paths.get(filename);

        if (!Files.exists(path)) {
            System.out.println("File not found: " + filename);
            return;
        }

        BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);

        System.out.println("File: " + path.getFileName());
        System.out.println("Size: " + attrs.size() + " bytes");
        System.out.println("Type: " + (attrs.isRegularFile() ? "Regular file" : attrs.isDirectory() ? "Directory" : "Other"));
        System.out.println("Path: " + path.toAbsolutePath());
        System.out.println("Modified: " + attrs.lastModifiedTime());

        String permissions = (Files.isReadable(path) ? "r" : "-") +
                (Files.isWritable(path) ? "w" : "-") +
                (Files.isExecutable(path) ? "x" : "-");
        System.out.println("Permissions: " + permissions);
    }

    private static void dnsLookup(String domain) throws IOException {
        InetAddress[] addresses = InetAddress.getAllByName(domain);
        System.out.println(domain + " has " + addresses.length + " IP addresses:");
        for (InetAddress addr : addresses) {
            System.out.println(addr.getHostAddress());
        }
    }

    private static void compareFiles(String file1, String file2) throws IOException {
        Path path1 = Paths.get(file1);
        Path path2 = Paths.get(file2);

        if (!Files.exists(path1) || !Files.exists(path2)) {
            System.out.println("One or both files not found.");
            return;
        }

        byte[] bytes1 = Files.readAllBytes(path1);
        byte[] bytes2 = Files.readAllBytes(path2);

        boolean identical = Arrays.equals(bytes1, bytes2);
        System.out.println("Files are identical: " + identical);
    }
}

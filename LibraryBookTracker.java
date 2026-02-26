import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class LibraryBookTracker {
    public static void main(String[] args) {
        try {
            if (args.length < 2) {
                throw new InsufficientArgumentsException("Fewer than two command-line arguments.");
            }

            String fileName = args[0];
            String op = args[1];

            if (!fileName.toLowerCase().endsWith(".txt")) {
                throw new InvalidFileNameException("First argument does not end with .txt.");
            }

            ArrayList<Book> bookList = new ArrayList<>();
            int initialErrors = countExistingErrors(); 

            FileReaderThread loader = new FileReaderThread(fileName, bookList);
            loader.start();
            loader.join();

            
            OperationAnalyzer worker = new OperationAnalyzer(fileName, op, bookList);
            worker.start();
            worker.join();

            ArrayList<Book> searchResults = worker.getSearchResults();
            int validRecords = loader.getValidRecords();
            int addedCount = worker.getAddedCount();
            int errorCount = initialErrors + loader.getErrorCount() + worker.getErrorCount();
            boolean isAddOp = worker.isAddOp();

            if (!searchResults.isEmpty()) {
                System.out.printf("\n%-30s %-20s %-15s %5s\n", "Title", "Author", "ISBN", "Copies");
                System.out.println("---------------------------------------------------------------------------");
                for (Book b : searchResults) {
                    System.out.printf("%-30.30s %-20.20s %-15s %5d\n", b.getTitle(), b.getAuthor(), b.getISBN(), b.getCopies());
                }
            }

            System.out.println("\nNumber of valid records processed: " + validRecords);
            System.out.println("Number of search results: " + (isAddOp ? 0 : searchResults.size()));
            System.out.println("Number of books added: " + addedCount);
            System.out.println("Number of errors encountered: " + errorCount);

        } catch (Exception e) {
            System.out.println(e.getClass().getSimpleName() + ": " + e.getMessage());
        } finally {
            System.out.println("Thank you for using the Library Book Tracker.");
        }
    }

    private static int countExistingErrors() {
        int count = 0;
        File f = new File("errors.log");
        if (f.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(f))) {
                while (br.readLine() != null) count++;
            } catch (IOException ignored) {}
        }
        return count;
    }

    public static synchronized void log(String path, String data, Exception e) {
        try {
            File catalogFile = new File(path);
            File parent = catalogFile.getAbsoluteFile().getParentFile();
            File errorFile = (parent != null) ? new File(parent, "errors.log") : new File("errors.log");
            try (PrintWriter pw = new PrintWriter(new FileWriter(errorFile, true))) {
                String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                pw.println("[" + time + "] INVALID LINE: \"" + data + "\" - " + e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        } catch (IOException ignored) {}
    }
}
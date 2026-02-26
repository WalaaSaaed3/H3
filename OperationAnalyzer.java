import java.io.*;
import java.util.ArrayList;
import java.util.Collections;

public class OperationAnalyzer extends Thread {
    private String fileName;
    private String op;
    private ArrayList<Book> bookList;
    private ArrayList<Book> searchResults = new ArrayList<>();
    private int addedCount = 0;
    private int errorCount = 0;
    private boolean isAddOp;

    public OperationAnalyzer(String fileName, String op, ArrayList<Book> bookList) {
        this.fileName = fileName;
        this.op = op;
        this.bookList = bookList;
        this.isAddOp = op.contains(":");
    }

    @Override
    public void run() {
        if (isAddOp) {
            try {
                String[] parts = op.split(":");
                if (parts.length != 4) throw new MalformedBookEntryException("Invalid add format");

                int copies = Integer.parseInt(parts[3].trim());
                Book nb = new Book(parts[0].trim(), parts[1].trim(), parts[2].trim(), copies);

                for (Book b : bookList) {
                    if (b.getISBN().equals(nb.getISBN())) {
                        throw new DuplicateISBNException("ISBN already exists");
                    }
                }

                bookList.add(nb);
                addedCount = 1;
                Collections.sort(bookList, (b1, b2) -> b1.getTitle().compareToIgnoreCase(b2.getTitle()));
                save(new File(fileName), bookList);
                searchResults.add(nb);
            } catch (Exception e) {
                LibraryBookTracker.log(fileName, op, e);
                errorCount++;
                System.out.println("Error: Could not add book. See errors.log");
            }
        } else {
            for (Book b : bookList) {
                if (b.getTitle().toLowerCase().contains(op.toLowerCase()) || b.getISBN().equals(op)) {
                    searchResults.add(b);
                }
            }
        }
    }

    private void save(File f, ArrayList<Book> list) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(f))) {
            for (Book b : list) pw.println(b.toString());
        }
    }

    public ArrayList<Book> getSearchResults() { return searchResults; }
    public int getAddedCount() { return addedCount; }
    public int getErrorCount() { return errorCount; }
    public boolean isAddOp() { return isAddOp; }
}
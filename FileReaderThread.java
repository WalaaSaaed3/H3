import java.io.*;
import java.util.ArrayList;

public class FileReaderThread extends Thread {
    private String fileName;
    private ArrayList<Book> bookList;
    private int validRecords = 0;
    private int errorCount = 0;

    public FileReaderThread(String fileName, ArrayList<Book> bookList) {
        this.fileName = fileName;
        this.bookList = bookList;
    }

    @Override
    public void run() {
        try {
            File f = new File(fileName);
            if (!f.exists()) {
                if (f.getParentFile() != null) f.getParentFile().mkdirs();
                f.createNewFile();
            }

            try (BufferedReader reader = new BufferedReader(new FileReader(f))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    try {
                        String[] parts = line.split(":");
                        if (parts.length != 4) throw new MalformedBookEntryException("Missing fields");

                        int copies = Integer.parseInt(parts[3].trim());
                        Book book = new Book(parts[0].trim(), parts[1].trim(), parts[2].trim(), copies);
                        bookList.add(book);
                        validRecords++;
                    } catch (BookCatalogException e) {
                        LibraryBookTracker.log(fileName, line, e);
                        errorCount++;
                    }
                }
            }
        } catch (IOException ignored) {}
    }

    public int getValidRecords() { return validRecords; }
    public int getErrorCount() { return errorCount; }
}
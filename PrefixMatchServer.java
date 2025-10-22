import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException; // New import for specific exception
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * PrefixMatchServer - A TCP server that loads a word list from a file and returns all words
 * matching a client-provided prefix.
 */
public class PrefixMatchServer {

    private final List<String> wordRepository;
    // CRITICAL: Ensure this port matches the client's port.
    private static final int PORT = 5001; 
    private static final String EXIT_COMMAND = "exit";
    private static final String WORD_FILE_NAME = "words.txt";
    private static final int SOCKET_READ_TIMEOUT = 180000; // 3 minutes timeout for reading

    public PrefixMatchServer() {
        // Attempt to load words from the file
        this.wordRepository = loadWordsFromFile();
        if (wordRepository.isEmpty()) {
            // This is the check to see if loading failed.
            System.err.println("CRITICAL: Word repository is empty or failed to load. Server shutting down.");
            System.err.println("Check 1: Is '" + WORD_FILE_NAME + "' in the same directory?");
            System.err.println("Check 2: Does the file contain words?");
            // We should not proceed if the core data is missing.
            System.exit(1); 
        } else {
            System.out.println("Loaded " + wordRepository.size() + " words from " + WORD_FILE_NAME + ".");
        }
    }

    /**
     * Loads the word list from the specified file on disk.
     * @return A List of words.
     */
    private List<String> loadWordsFromFile() {
        List<String> words = new ArrayList<>();
        File file = new File(WORD_FILE_NAME);

        // Check for file existence before trying to read
        if (!file.exists()) {
             System.err.println("Error: The word file '" + WORD_FILE_NAME + "' was not found at: " + file.getAbsolutePath());
             return words; // Return empty list on failure
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String word = line.trim();
                if (!word.isEmpty()) {
                    words.add(word);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading the word file: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>(); // Return empty list on I/O error
        }
        return words;
    }

    /**
     * Finds all words in the repository that start with the given prefix.
     * The search is case-insensitive.
     * @param prefix The search prefix.
     * @return A comma-separated string of matching words.
     */
    private String findPrefixMatches(String prefix) {
        if (prefix == null || prefix.trim().isEmpty()) {
            return "";
        }
        // Case-insensitive matching
        final String lowerCasePrefix = prefix.trim().toLowerCase();

        // Use Java Stream API to efficiently filter and join matches
        String result = wordRepository.stream()
            .filter(word -> word.toLowerCase().startsWith(lowerCasePrefix))
            .collect(Collectors.joining(", "));
            
        // Added log for debugging on server side
        System.out.println("Prefix: '" + prefix + "', Matches: " + (result.isEmpty() ? "(No matches)" : result.split(", ").length + " found."));
        
        return result;
    }

    /**
     * Handles the communication with a single client socket in its own thread.
     */
    private void handleClient(Socket clientSocket) {
        String clientAddress = clientSocket.getInetAddress().getHostAddress() + ":" + clientSocket.getPort();
        System.out.println("\nClient connected: " + clientAddress);

        try {
            // Set a read timeout to prevent permanent blocking
            clientSocket.setSoTimeout(SOCKET_READ_TIMEOUT);
            
            try (
                BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true); // 'true' for auto-flush
            ) {
                String clientPrefix;
                while ((clientPrefix = in.readLine()) != null) {
                    if (clientPrefix.equalsIgnoreCase(EXIT_COMMAND)) {
                        System.out.println("Client " + clientAddress + " disconnected by sending 'exit'.");
                        break;
                    }

                    System.out.println("Received from " + clientAddress + ": '" + clientPrefix + "'");
                    
                    String matches = findPrefixMatches(clientPrefix);
                    
                    // Send the comma-separated string back to the client
                    out.println(matches);
                }
            }
        } catch (SocketTimeoutException e) {
            // Specific handling for a timeout, which means the client stopped sending data
            System.err.println("Client " + clientAddress + " timed out. Closing connection.");
        } catch (IOException e) {
            // Log connection closed or general I/O error
            System.err.println("Error handling client " + clientAddress + ": " + e.getMessage());
        } finally {
            try {
                if (!clientSocket.isClosed()) {
                    clientSocket.close();
                }
                System.out.println("Connection closed for client: " + clientAddress);
            } catch (IOException e) {
                System.err.println("Error closing socket: " + e.getMessage());
            }
        }
    }

    /**
     * Starts the TCP server, listening for client connections.
     */
    public void start() {
        System.out.println("Starting Prefix Match Server on port " + PORT + "...");
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server listening. Waiting for clients...");

            while (true) {
                // Wait for a client connection
                Socket clientSocket = serverSocket.accept();
                // Handle the client in a new thread
                new Thread(() -> handleClient(clientSocket)).start();
            }

        } catch (IOException e) {
            System.err.println("Could not start server on port " + PORT + ": " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        new PrefixMatchServer().start();
    }
}
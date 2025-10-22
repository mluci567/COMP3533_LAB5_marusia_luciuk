import java.io.*;
import java.net.Socket;
import java.net.UnknownHostException;
// Removed unused import: import java.util.Scanner; 

/**
 * PrefixMatchClient - a TCP client that connects to the server, sends word 
 * prefixes, and displays the matching words received from the server
 */
public class PrefixMatchClient {

    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 5001;
    private static final String EXIT_COMMAND = "exit";

    public static void main(String[] args) {
        System.out.println("Connecting to server at " + SERVER_HOST + ":" + SERVER_PORT + "...");

        try (
            // establish the connection to the server
            Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
            
            // set up communication streams (PrintWriter now explicitly flushes line by line)
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true); 
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            
            // Replaced Scanner with BufferedReader for consistent line-based input
            BufferedReader console = new BufferedReader(new InputStreamReader(System.in))
        ) {
            System.out.println("Connection established! Type a word prefix or type '" + EXIT_COMMAND + "' to quit.");
            
            String userInput;
            while (true) {
                // prompt 
                System.out.print("\nEnter prefix: ");
                
                // read input from the buffered console input stream
                // readLine() from BufferedReader is more reliable than Scanner for console input loops
                userInput = console.readLine();
                
                if (userInput == null) {
                    out.println(EXIT_COMMAND); // EOF reached (e.g., Ctrl+D)
                    break;
                }
                
                userInput = userInput.trim();

                if (userInput.equalsIgnoreCase(EXIT_COMMAND)) {
                    out.println(EXIT_COMMAND); // Notify server of disconnection
                    break;
                }
                
                if (userInput.isEmpty()) {
                    System.out.println("Please enter a non-empty prefix.");
                    continue;
                }

                // Send prefix to server. PrintWriter with 'true' (auto-flush) ensures immediate sending.
                out.println(userInput); 

                // Read response from server (blocking call, waits for server)
                String serverResponse = in.readLine();
                
                // display result
                if (serverResponse == null) {
                    System.out.println("\nServer closed the connection unexpectedly.");
                    break;
                }

                if (serverResponse.isEmpty()) {
                    System.out.println("The following words start with " + userInput + ": (No matches found)");
                } else {
                    System.out.println("The following words start with " + userInput + ": " + serverResponse);
                }
            }

        } catch (UnknownHostException e) {
            System.err.println("Error: Host " + SERVER_HOST + " not found.");
        } catch (IOException e) {
            System.err.println("I/O Error: Could not establish or maintain connection with the server.");
            System.err.println("Ensure the server is running on port " + SERVER_PORT + ".");
        }
    }
}

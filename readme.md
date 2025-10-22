This application consists of two Java programs communicating via TCP sockets: a Server that provides word matching services, and a Client that interacts with the user.

The server loads a word repository from the words.txt file and returns all words that share the prefix requested by the client.

1. Prerequisites

You must have the following installed on your system:

Java Development Kit (JDK) 8 or newer: Required for compiling and running the Java programs.

The three necessary files saved in the same directory:

PrefixMatchServer.java

PrefixMatchClient.java

words.txt (the word repository file)

2. How to Run the Programs

Follow these steps in separate terminal windows for the server and client.

Step 1: Compile the Java Files

Use the Java compiler (javac) to compile both the server and client source files.

javac PrefixMatchServer.java PrefixMatchClient.java


Step 2: Start the Server

The server must be running before the client can connect. It will load the word list from words.txt and listen for incoming connections on port 5001.

Open Terminal 1 (Server):

java PrefixMatchServer


Expected Output:

Starting Prefix Match Server on port 5001...
Loaded [number] words from words.txt.
Server listening. Waiting for clients...


Step 3: Start the Client

Open a second terminal window to run the client. It will immediately attempt to establish a connection with the server.

Open Terminal 2 (Client):

java PrefixMatchClient


Expected Output:

Connecting to server at localhost:5001...
Connection established! Type a word prefix or type 'exit' to quit.


Step 4: Interact and Test

The client will prompt you to enter a prefix.

Example Interaction:

Action

Client Input

Client Output

Server Output (Terminal 1)

Request 1

yel

The following words start with yel: yell, yellow, yellowish, Yellowknife, Yellowstone, yelp

Client connected: 127.0.0.1:xxxxx (first connection only); Received from 127.0.0.1:xxxxx: 'yel'

Request 2

auto

The following words start with auto: auto, autobiography, autoclave, autocollimate, autocorrelate, autocracy, autocrat, autocratic, autograph, automat, automata, automate, automatic, automaton, automobile, automorphic, automorphism, automotive, autonomic, autonomous, autonomy, autopsy, autosuggestible, autotransformer

Received from 127.0.0.1:xxxxx: 'auto'

Step 5: Stop the Client (Sending 'exit')

To gracefully close the client connection, enter the special command:

Action

Client Input

Stop

exit

The client program will terminate, and the server will log the disconnection but remain running to serve other potential clients.

3. Key Design Notes

TCP Protocol: The application uses TCP (Transmission Control Protocol) to ensure reliable, ordered delivery of the prefix request and the word list response.

Concurrency: The server handles each new client connection in a separate thread, allowing multiple users to connect and request prefix matches simultaneously.

Kill Command: The client program uses the word exit (case-insensitive) to signal the server to close that specific socket connection.

Case-Insensitive Search: The server performs a case-insensitive search for matching prefixes.
package com.server.UpHill;
import java.io.*;
import java.net.*;
import java.util.UUID;

/**

 * Handles client connections and command delegation.
 */
public class SocketServer {
    private static final Graph graph = new Graph();
    private static final GraphService graphService = new GraphService();

        public static void main(String[] args) {
            int port = 12345;

            try (ServerSocket serverSocket = new ServerSocket(port)) {

                while (true) {

                    Socket socket = serverSocket.accept();

                    // Spawn a new thread for each concurrent session
                    new Thread(() -> {
                        try {
                            // 30-second inactivity timeout
                            socket.setSoTimeout(30000);
                            handleserver(socket);
                        } catch (IOException e) {
                            System.out.println("Connection closed: " + e.getMessage());
                        } finally {
                            try {
                                socket.close();
                            } catch (IOException e) {
                            }
                        }
                    }).start();
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        }

    /**
     * Manages the communication and lifecycle for a client session.
     * Handles the initial handshake, message loop, and session termination.
     * * @param socket  active socket connection for the current client.
     */
        private static void handleserver(Socket socket) throws IOException {
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            String sessionId = UUID.randomUUID().toString();
            long startTime = System.currentTimeMillis();
            String clientName = "Unknown";

            // first message back to client
            out.println("HI, I AM " + sessionId);

            try {
                String inputLine;
                while ((inputLine = in.readLine()) != null) {

                    if (inputLine.startsWith("HI, I AM ")) {
                        //name is after "HI, I AM "
                        clientName = inputLine.substring(9);
                        out.println("HI " + clientName);
                        continue;
                    }
                    if (inputLine.equals("BYE MATE!")) {
                        sendGoodbye(out, clientName, startTime);
                        return; // Ends the loop
                    }

                    // Delegate graph-related commands
                    String response = executeCommand(inputLine);
                    if (response != null) {
                        out.println(response);
                    }

                }
            } catch (SocketTimeoutException e) {
                //Handle 30s inactivity
                sendGoodbye(out, clientName, startTime);
            }
        }

    /**
     * Sends the goodbye message and the total session duration.
     * * @param out  PrintWriter used to send data to the client.
     * @param name  client name.
     * @param startTime  system time when the session started.
     */
        private static void sendGoodbye(PrintWriter out, String name, long startTime) {
            long duration = System.currentTimeMillis() - startTime;
            out.println("BYE " + name + ", WE SPOKE FOR " + duration + " MS");
        }

    /**
     * Resolve the input and choose between Graph or GraphService methods.
     * * @param line command  received from the client.
     * @return A String containing the command result or an error message to be sent back to the client.
     */
    private static String executeCommand(String line) {

        if (line == null || line.trim().isEmpty()) return null;

        try {

            // Node
            if (line.startsWith("ADD NODE ")) return graph.addNode(line.substring(9));
            if (line.startsWith("REMOVE NODE ")) return graph.removeNode(line.substring(12));

            // Edge
            if (line.startsWith("ADD EDGE ")) {
                String[] p = line.split(" ");
                if (p.length == 5) {
                    return graph.addEdge(p[2], p[3], Integer.parseInt(p[4]));
                }
            }

            if (line.startsWith("REMOVE EDGE ")) {
                String[] p = line.split(" ");
                if (p.length == 4) {
                    return graph.removeEdge(p[2], p[3]);
                }
            }

           //GraphService, for algorithmic processing
            if (line.startsWith("SHORTEST PATH ")) {
                String[] p = line.split(" ");
                if (p.length == 4) {
                    // p[0]="SHORTEST", p[1]="PATH", p[2]=X, p[3]=Y
                    return graphService.shortestPath(graph, p[2], p[3]);
                }
            }

            if (line.startsWith("CLOSER THAN ")) {
                String[] p = line.split(" ");
                // p[0]=CLOSER, p[1]=THAN, p[2]=weight, p[3]=nodeName
                if (p.length == 4) {
                    try {
                        int limit = Integer.parseInt(p[2]);
                        String nodeName = p[3];
                        return graphService.closerThan(graph, Integer.parseInt(p[2]), p[3]);
                    } catch (NumberFormatException e) {
                        return "SORRY, I DID NOT UNDERSTAND THAT";
                    }
                }
            }
        } catch (Exception e) {
            //bad command
            return "SORRY, I DID NOT UNDERSTAND THAT";
        }

        return "SORRY, I DID NOT UNDERSTAND THAT";
    }
    }
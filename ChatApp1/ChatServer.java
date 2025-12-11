import java.io.*;
import java.net.*;
import java.util.*;

public class ChatServer {

    private static HashMap<String, PrintWriter> users = new HashMap<>();

    public static void main(String[] args) {
        try {
            ServerSocket server = new ServerSocket(5000);
            System.out.println("Server started on port 5000");

            while (true) {
                Socket socket = server.accept();
                System.out.println("New client connected!");
                new ClientHandler(socket).start();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

   
    public static void broadcast(String msg) {
        for (PrintWriter pw : users.values()) {
            pw.println(msg);
        }
    }


    public static void sendPrivate(String targetUser, String msg) {
        PrintWriter pw = users.get(targetUser);
        if (pw != null) {
            pw.println(msg);
        }
    }

    
    static class ClientHandler extends Thread {
        Socket socket;
        BufferedReader in;
        PrintWriter out;
        String username;

        public ClientHandler(Socket socket) {
            this.socket = socket;
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        public void run() {
            try {
               
                out.println("Enter username: ");
                username = in.readLine();

               
                if (users.containsKey(username)) {
                    out.println("❌ Username already taken. Please restart with another name.");
                    socket.close();
                    return;
                }

               
                users.put(username, out);
                broadcast("🔵 " + username + " joined the chat!");

                String msg;

                while ((msg = in.readLine()) != null) {

                
                    if (msg.startsWith("/msg")) {
                        String[] parts = msg.split(" ", 3);

                        if (parts.length < 3) {
                            out.println("❌ Usage: /msg <username> <message>");
                            continue;
                        }

                        String target = parts[1];
                        String privateMsg = parts[2];

                        if (users.containsKey(target)) {
                            sendPrivate(target, "📩 [Private] " + username + ": " + privateMsg);
                        } else {
                            out.println("❌ User not found: " + target);
                        }

                        continue; 
                    }

                  
                    broadcast(username + ": " + msg);
                }

            } catch (Exception e) {
                System.out.println(username + " disconnected");
            } finally {
                try {
                    users.remove(username);
                    broadcast("🔴 " + username + " left the chat");
                    socket.close();
                } catch (Exception ex) {}
            }
        }
    }
}


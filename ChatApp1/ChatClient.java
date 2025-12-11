import java.io.*;
import java.net.*;

public class ChatClient {
    public static void main(String[] args) {
        try {
            Socket socket = new Socket("localhost", 5000);

            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader userInput = new BufferedReader(new InputStreamReader(System.in));

           
            System.out.println(in.readLine());
            out.println(userInput.readLine());

           
            new Thread(() -> {
                String msg;
                try {
                    while ((msg = in.readLine()) != null) {
                        System.out.println(msg);
                    }
                } catch (Exception e) {}
            }).start();

           
            String message;
            while ((message = userInput.readLine()) != null) {
                out.println(message);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}


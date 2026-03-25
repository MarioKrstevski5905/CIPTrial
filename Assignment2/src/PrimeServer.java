import java.io.*;
import java.net.*;

public class PrimeServer {

    public static void main(String[] args) {
        int port = 8080;
        System.out.printf("Server started on port %d%n", port);

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            boolean running = true;
            while (running) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected");
                Thread worker = new Thread(new PrimeWorker(clientSocket));
                worker.start();
            }
        } catch (IOException e) {
            System.out.printf("Server error: %s%n", e.getMessage());
        }
    }
}

class PrimeWorker implements Runnable {
    private Socket socket;

    public PrimeWorker(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String input = in.readLine();
            String threadName = Thread.currentThread().getName();

            if ("exit".equalsIgnoreCase(input)) {
                System.out.println("Client requested shutdown");
                out.println("Server shutting down");
                socket.close();
                System.exit(0);
            }

            try {
                int number = Integer.parseInt(input);
                System.out.printf("%s: Checking if %d is prime%n", threadName, number);
                String result = checkPrime(number);
                System.out.printf("%s: %s%n", threadName, result);
                out.println(result);
                System.out.println("Results sent to client");
            } catch (NumberFormatException e) {
                System.out.printf("%s: Invalid input (not a number)%n", threadName);
                out.println("Invalid input: not a number");
            }

            socket.close();
            System.out.println("Client disconnected");
        } catch (IOException e) {
            System.out.printf("Worker error: %s%n", e.getMessage());
        }
    }

    private String checkPrime(int n) {
        if (n <= 1) return "NOT PRIME (numbers <= 1 are not prime)";
        if (n == 2) return "PRIME";
        if (n % 2 == 0) return "NOT PRIME (divisible by 2)";
        for (int i = 3; i <= Math.sqrt(n); i += 2) {
            if (n % i == 0) {
                return String.format("NOT PRIME (divisible by %d)", i);
            }
        }
        return "PRIME";
    }
}

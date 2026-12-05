import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

public class ArtServer {

        static class Artwork{
            int id;
             String title; 
             String category; 
             String size; 
             String price; 
             String image;
            boolean sold;
                    Artwork(int id, String title, String category, String size, String price, String image, boolean sold) {
            this.id = id;
            this.title = title;
            this.category = category;
            this.size = size;
            this.price = price;
            this.image = image;
            this.sold = sold;
        }

        public String toJson() {
            return String.format(
                "{\"id\":%d,\"title\":\"%s\",\"category\":\"%s\",\"size\":\"%s\",\"price\":\"%s\",\"image\":\"%s\",\"sold\":%b}",
                id, title, category, size, price, image, sold
            );
        }
    }

    // Data model for each artwork
    //record Artwork(int id, String title, String category, String size, String price, String image, boolean sold) {
      //  public String toJson() {
        //    return String.format(
          //      "{\"id\":%d,\"title\":\"%s\",\"category\":\"%s\",\"size\":\"%s\",\"price\":\"%s\",\"image\":\"%s\",\"sold\":%b}",
            //    id, title, category, size, price, image, sold
            //);
        //}

    public static void main(String[] args) throws IOException {
        // 1. Add or edit your artworks here
        List<Artwork> artworks = List.of(
            new Artwork(1, "Monsoon Evening in Bengaluru", "Painting", "24 x 36 in", "₹6,500", "images/art1.jpg", false),
            new Artwork(2, "Golden Geometry", "Digital", "16 x 20 in", "₹2,800", "images/art2.jpg", false),
            new Artwork(3, "Charcoal Study IV", "Sketch", "12 x 16 in", "₹3,500", "images/art3.jpg", true),
            new Artwork(4, "Crimson Horizon", "Painting", "30 x 40 in", "₹9,000", "images/art4.jpg", false)
        );

        int port = System.getenv("PORT") != null ? Integer.parseInt(System.getenv("PORT")) : 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        //HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // 2. GET /api/artworks -> Returns all artworks as JSON
        server.createContext("/api/artworks", exchange -> {
            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                String json = "[" + artworks.stream().map(Artwork::toJson).collect(Collectors.joining(",")) + "]";
                sendResponse(exchange, 200, "application/json", json.getBytes(StandardCharsets.UTF_8));
            }
        });

        // 3. POST /api/inquire -> Receives buyer inquiries from the frontend
        server.createContext("/api/inquire", exchange -> {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                InputStream is = exchange.getRequestBody();
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                System.out.println("\n=== NEW BUYER INQUIRY ===");
                System.out.println(body);
                System.out.println("=========================\n");

                String reply = "{\"status\":\"success\",\"message\":\"Inquiry received!\"}";
                sendResponse(exchange, 200, "application/json", reply.getBytes(StandardCharsets.UTF_8));
            }
        });

        // 4. Static File Server -> Serves index.html, style.css, and images
        server.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) path = "/index.html";

            Path file = Paths.get("public" + path);
            if (Files.exists(file) && !Files.isDirectory(file)) {
                String mimeType = getMimeType(path);
                sendResponse(exchange, 200, mimeType, Files.readAllBytes(file));
            } else {
                String notFound = "404 File Not Found";
                sendResponse(exchange, 404, "text/plain", notFound.getBytes(StandardCharsets.UTF_8));
            }
        });

        server.start();
        //System.out.println("Art Gallery Server running at: http://localhost:8080");
        System.out.println("Art Gallery Server running on port " + port);
    }

    private static void sendResponse(com.sun.net.httpserver.HttpExchange exchange, int status, String contentType, byte[] data) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=UTF-8");
        exchange.sendResponseHeaders(status, data.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(data);
        }
    }

    private static String getMimeType(String path) {
        if (path.endsWith(".html")) return "text/html";
        if (path.endsWith(".css")) return "text/css";
        if (path.endsWith(".js")) return "application/javascript";
        if (path.endsWith(".png")) return "image/png";
        if (path.endsWith(".jpg") || path.endsWith(".jpeg")) return "image/jpeg";
        return "application/octet-stream";
    }
}

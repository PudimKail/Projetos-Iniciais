import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLConnection;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Server {
    private static final int PORT = 8000;
    private static final ProdutorService service = new ProdutorService();

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/", Server::handleStatic);
        server.createContext("/produtores", Server::handleProdutores);
        server.createContext("/produtores/", Server::handleProdutorCpf);
        server.setExecutor(null);
        System.out.println("Server started on http://localhost:" + PORT);
        server.start();
    }

    // Serve files from public/ folder
    private static void handleStatic(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        if (!method.equalsIgnoreCase("GET")) {
            send(exchange, 405, "Method Not Allowed");
            return;
        }

        String uriPath = exchange.getRequestURI().getPath();
        if (uriPath.equals("/") || uriPath.equals("")) uriPath = "/index.html";

        // Prevent directory traversal
        if (uriPath.contains("..")) {
            send(exchange, 400, "Bad request");
            return;
        }

        Path filePath = Path.of("public" + uriPath);
        if (!Files.exists(filePath) || Files.isDirectory(filePath)) {
            send(exchange, 404, "Not Found");
            return;
        }

        String contentType = URLConnection.guessContentTypeFromName(filePath.getFileName().toString());
        if (contentType == null) contentType = "application/octet-stream";
        exchange.getResponseHeaders().add("Content-Type", contentType + "; charset=UTF-8");
        byte[] bytes = Files.readAllBytes(filePath);
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    // /produtores -> GET (list) or POST (create)
    private static void handleProdutores(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        if (method.equalsIgnoreCase("GET")) {
            List<Produtor> todos = service.findAll();
            String json = toJsonList(todos);
            exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
            sendJson(exchange, 200, json);
            return;
        }

        if (method.equalsIgnoreCase("POST")) {
            String body = readBody(exchange);
            try {
                // parse form-urlencoded body
                var map = parseForm(body);
                Produtor p = new Produtor(
                        map.getOrDefault("nome", ""),
                        map.getOrDefault("cpf", ""),
                        map.getOrDefault("telefone", ""),
                        map.getOrDefault("cidade", ""),
                        map.getOrDefault("estado", ""),
                        map.getOrDefault("nomePropriedade", "")
                );
                boolean ok = service.add(p);
                if (ok) {
                    sendJson(exchange, 201, "{\"message\":\"created\"}");
                } else {
                    sendJson(exchange, 409, "{\"message\":\"CPF already exists or invalid data\"}");
                }
            } catch (Exception e) {
                sendJson(exchange, 400, "{\"message\":\"invalid data\"}");
            }
            return;
        }

        send(exchange, 405, "Method Not Allowed");
    }

    // /produtores/{cpf}
    private static void handleProdutorCpf(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        String prefix = "/produtores/";
        if (!path.startsWith(prefix)) {
            send(exchange, 400, "Bad Request");
            return;
        }
        String cpfRaw = path.substring(prefix.length());
        String cpf = URLDecoder.decode(cpfRaw, StandardCharsets.UTF_8);

        if (cpf.isEmpty()) { send(exchange, 400, "Bad Request"); return; }

        if (method.equalsIgnoreCase("GET")) {
            Produtor p = service.findByCpf(cpf);
            if (p == null) { sendJson(exchange, 404, "{\"message\":\"not found\"}"); }
            else { sendJson(exchange, 200, toJson(p)); }
            return;
        }

        if (method.equalsIgnoreCase("PUT")) {
            String body = readBody(exchange);
            try {
                var map = parseForm(body);
                Produtor novos = new Produtor(
                        map.getOrDefault("nome", ""),
                        map.getOrDefault("cpf", ""),
                        map.getOrDefault("telefone", ""),
                        map.getOrDefault("cidade", ""),
                        map.getOrDefault("estado", ""),
                        map.getOrDefault("nomePropriedade", "")
                );
                boolean ok = service.update(cpf, novos);
                if (ok) sendJson(exchange, 200, "{\"message\":\"updated\"}");
                else sendJson(exchange, 404, "{\"message\":\"not found or duplicate CPF\"}");
            } catch (Exception e) {
                sendJson(exchange, 400, "{\"message\":\"invalid data\"}");
            }
            return;
        }

        if (method.equalsIgnoreCase("DELETE")) {
            boolean ok = service.delete(cpf);
            if (ok) sendJson(exchange, 200, "{\"message\":\"deleted\"}");
            else sendJson(exchange, 404, "{\"message\":\"not found\"}");
            return;
        }

        send(exchange, 405, "Method Not Allowed");
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()){
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static void send(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()){
            os.write(bytes);
        }
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()){
            os.write(bytes);
        }
    }

    // Helpers: simple JSON serialization and form parsing (no external libs)
    private static String jsonEscape(String s){
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }

    private static String toJson(Produtor p){
        return "{" +
                "\"nome\":\"" + jsonEscape(p.getNome()) + "\"," +
                "\"cpf\":\"" + jsonEscape(p.getCpf()) + "\"," +
                "\"telefone\":\"" + jsonEscape(p.getTelefone()) + "\"," +
                "\"cidade\":\"" + jsonEscape(p.getCidade()) + "\"," +
                "\"estado\":\"" + jsonEscape(p.getEstado()) + "\"," +
                "\"nomePropriedade\":\"" + jsonEscape(p.getNomePropriedade()) + "\"" +
                "}";
    }

    private static String toJsonList(List<Produtor> list){
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        boolean first = true;
        for (Produtor p : list){
            if (!first) sb.append(",");
            sb.append(toJson(p));
            first = false;
        }
        sb.append("]");
        return sb.toString();
    }

    private static java.util.Map<String,String> parseForm(String body){
        java.util.Map<String,String> map = new java.util.HashMap<>();
        if (body == null || body.isEmpty()) return map;
        String[] pairs = body.split("&");
        for (String pair : pairs){
            String[] kv = pair.split("=",2);
            String k = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String v = kv.length>1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            map.put(k,v);
        }
        return map;
    }
}

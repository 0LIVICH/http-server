package ru.netology;

import java.io.BufferedOutputStream;
import java.io.IOException;

/**
 * Главный класс для демонстрации работы HTTP сервера
 */
public class App {
    public static void main(String[] args) {
        final Server server = new Server();
        
        // Добавление обработчиков (handlers)
        server.addHandler("GET", "/messages", new Handler() {
            public void handle(Request request, BufferedOutputStream responseStream) {
                try {
                    String response = "HTTP/1.1 200 OK\r\n" +
                                     "Content-Type: text/plain; charset=utf-8\r\n" +
                                     "Content-Length: 25\r\n" +
                                     "Connection: close\r\n\r\n" +
                                     "GET /messages - обработчик";
                    responseStream.write(response.getBytes());
                    responseStream.flush();
                } catch (IOException e) {
                    System.err.println("Ошибка отправки ответа: " + e.getMessage());
                }
            }
        });
        
        server.addHandler("POST", "/messages", new Handler() {
            public void handle(Request request, BufferedOutputStream responseStream) {
                try {
                    String body = request.getBody() != null ? request.getBody() : "Нет данных";
                    String responseBody = "POST /messages - обработчик. Тело запроса: " + body;
                    String response = "HTTP/1.1 200 OK\r\n" +
                                     "Content-Type: text/plain; charset=utf-8\r\n" +
                                     "Content-Length: " + responseBody.getBytes().length + "\r\n" +
                                     "Connection: close\r\n\r\n" +
                                     responseBody;
                    responseStream.write(response.getBytes());
                    responseStream.flush();
                } catch (IOException e) {
                    System.err.println("Ошибка отправки ответа: " + e.getMessage());
                }
            }
        });
        
        // Добавим обработчик для корневого пути
        server.addHandler("GET", "/", new Handler() {
            public void handle(Request request, BufferedOutputStream responseStream) {
                try {
                    String response = "HTTP/1.1 200 OK\r\n" +
                                     "Content-Type: text/html; charset=utf-8\r\n" +
                                     "Content-Length: 200\r\n" +
                                     "Connection: close\r\n\r\n" +
                                     "<html><body>" +
                                     "<h1>HTTP Server</h1>" +
                                     "<p>Сервер работает!</p>" +
                                     "<p>Доступные эндпоинты:</p>" +
                                     "<ul><li>GET /messages</li><li>POST /messages</li></ul>" +
                                     "</body></html>";
                    responseStream.write(response.getBytes());
                    responseStream.flush();
                } catch (IOException e) {
                    System.err.println("Ошибка отправки ответа: " + e.getMessage());
                }
            }
        });
        
        // Запускаем сервер на порту 9999
        server.listen(9999);
    }
}

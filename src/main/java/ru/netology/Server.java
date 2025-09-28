package ru.netology;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * HTTP сервер с поддержкой обработчиков и ThreadPool
 */
public class Server {
    private final ExecutorService threadPool;
    private final Map<String, Handler> handlers;
    private volatile boolean isRunning;

    public Server() {
        // Создаем ThreadPool на 64 потока
        this.threadPool = Executors.newFixedThreadPool(64);
        this.handlers = new HashMap<>();
        this.isRunning = false;
    }

    /**
     * Добавляет обработчик для определенного метода и пути
     */
    public void addHandler(String method, String path, Handler handler) {
        String key = method + " " + path;
        handlers.put(key, handler);
    }

    /**
     * Запускает сервер на указанном порту
     */
    public void listen(int port) {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            isRunning = true;
            System.out.println("Сервер запущен на порту " + port);
            
            while (isRunning) {
                try {
                    Socket socket = serverSocket.accept();
                    // Передаем обработку подключения в ThreadPool
                    threadPool.submit(() -> handleConnection(socket));
                } catch (IOException e) {
                    if (isRunning) {
                        System.err.println("Ошибка при принятии подключения: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Ошибка запуска сервера: " + e.getMessage());
        } finally {
            threadPool.shutdown();
        }
    }

    /**
     * Обрабатывает конкретное подключение
     */
    private void handleConnection(Socket socket) {
        try {
            Request request = new Request(socket);
            BufferedOutputStream responseStream = new BufferedOutputStream(socket.getOutputStream());
            
            String key = request.getMethod() + " " + request.getPath();
            Handler handler = handlers.get(key);
            
            if (handler != null) {
                handler.handle(request, responseStream);
            } else {
                // Если обработчик не найден, отправляем 404
                sendNotFound(responseStream);
            }
        } catch (IOException e) {
            System.err.println("Ошибка обработки подключения: " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                System.err.println("Ошибка закрытия сокета: " + e.getMessage());
            }
        }
    }

    /**
     * Отправляет ответ 404 Not Found
     */
    private void sendNotFound(BufferedOutputStream responseStream) throws IOException {
        String response = "HTTP/1.1 404 Not Found\r\n" +
                         "Content-Length: 0\r\n" +
                         "Connection: close\r\n\r\n";
        responseStream.write(response.getBytes());
        responseStream.flush();
    }

    /**
     * Останавливает сервер
     */
    public void stop() {
        isRunning = false;
        threadPool.shutdown();
    }
}

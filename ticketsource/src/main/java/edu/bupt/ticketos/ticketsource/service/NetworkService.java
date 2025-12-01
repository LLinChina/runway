package edu.bupt.ticketos.ticketsource.service;

import edu.bupt.ticketos.protocol.Message; // 确保 protocol 包已复制
import javafx.application.Platform;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 客户端网络服务 (单例).
 * (这个文件与 client 项目中的 NetworkService.java 几乎完全相同)
 */
public class NetworkService {

  // 1. 单例
  private static final NetworkService instance = new NetworkService();

  // 2. 网络资源
  private Socket socket;
  private ObjectOutputStream out;
  private ObjectInputStream in;

  // 3. 后台线程
  private final ExecutorService listenerExecutor = Executors.newSingleThreadExecutor();
  private volatile boolean isRunning = false;

  // 4. UI 回调
  private ServerResponseListener responseListener;

  private NetworkService() {}

  public static NetworkService getInstance() {
    return instance;
  }

  public void connect(String host, int port) {
    if (isRunning) return;
    try {
      socket = new Socket(host, port);
      out = new ObjectOutputStream(socket.getOutputStream());
      in = new ObjectInputStream(socket.getInputStream());
      isRunning = true;
      startListenerThread();
      System.out.println("NetworkService: Connected to server at " + host + ":" + port);

    } catch (IOException e) {
      System.err.println("NetworkService: Connection failed: " + e.getMessage());
      if (responseListener != null) {
        Platform.runLater(() -> responseListener.onConnectionFailed(e.getMessage()));
      }
    }
  }

  private void startListenerThread() {
    listenerExecutor.submit(() -> {
      try {
        Object inputObject;
        while (isRunning && (inputObject = in.readObject()) != null) {
          if (inputObject instanceof Message) {
            Message msg = (Message) inputObject;
            System.out.println("NetworkService: Received from server: " + msg.getMsgType());
            if (responseListener != null) {
              Platform.runLater(() -> responseListener.onServerResponse(msg));
            }
          }
        }
      } catch (SocketException e) {
        if (isRunning) {
          System.err.println("NetworkService: Connection lost (Socket closed).");
          Platform.runLater(() -> responseListener.onConnectionFailed("服务器连接已断开"));
        }
      } catch (IOException | ClassNotFoundException e) {
        if (isRunning) {
          System.err.println("NetworkService: Error reading from server: " + e.getMessage());
          Platform.runLater(() -> responseListener.onConnectionFailed(e.getMessage()));
        }
      } finally {
        isRunning = false;
        System.out.println("NetworkService: Listener thread stopped.");
      }
    });
  }

  public void sendMessage(Message msg) {
    if (!isRunning || out == null) {
      System.err.println("NetworkService: Not connected. Cannot send message.");
      return;
    }
    try {
      out.writeObject(msg);
      out.reset(); 
      out.flush();
      System.out.println("NetworkService: Sent to server: " + msg.getMsgType());
    } catch (IOException e) {
      System.err.println("NetworkService: Error sending message: " + e.getMessage());
      Platform.runLater(() -> responseListener.onConnectionFailed("发送消息失败: " + e.getMessage()));
    }
  }

  public void close() {
    isRunning = false;
    listenerExecutor.shutdownNow(); 
    try {
      if (in != null) in.close();
      if (out != null) out.close();
      if (socket != null) socket.close();
    } catch (IOException e) {
      System.err.println("NetworkService: Error closing resources: " + e.getMessage());
    }
    System.out.println("NetworkService: Closed.");
  }

  public void setResponseListener(ServerResponseListener listener) {
    this.responseListener = listener;
  }

  // --- 内部接口 ---
  public interface NetworkServiceInjector {
    void injectNetworkService(NetworkService service);
  }

  public interface ServerResponseListener {
    void onServerResponse(Message msg);
    void onConnectionFailed(String errorMsg);
  }
}
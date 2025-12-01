package edu.bupt.ticketos.ticketsource;

import edu.bupt.ticketos.ticketsource.service.NetworkService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * JavaFX App (票源系统)
 */
public class App extends Application {

  private NetworkService networkService;

  @Override
  public void start(Stage stage) throws IOException {
    // 1. 初始化网络服务
    networkService = NetworkService.getInstance();
    networkService.connect("127.0.0.1", 6666); // 连接到服务器

    // 2. 加载 FXML
    FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("ui/mainView.fxml"));
    Parent root = fxmlLoader.load();
    
    // 3. 注入 NetworkService 到控制器
    Object controller = fxmlLoader.getController();
    if (controller instanceof NetworkService.NetworkServiceInjector) {
      ((NetworkService.NetworkServiceInjector) controller).injectNetworkService(networkService);
    } else {
      System.err.println("Error: Controller must implement NetworkServiceInjector");
    }

    Scene scene = new Scene(root, 700, 500);
    stage.setTitle("票源管理系统 (Client " + (int)(Math.random() * 1000) + ")");
    stage.setScene(scene);
    stage.show();
  }

  /**
   * 窗口关闭时，关闭 Socket
   */
  @Override
  public void stop() {
    System.out.println("App i s closing. Shutting down network service...");
    if (networkService != null) {
      networkService.close();
    }
  }

  public static void main(String[] args) {
    launch();
  }
}
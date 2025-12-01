package edu.bupt.ticketos.ticketsource.ui;

import edu.bupt.ticketos.ticketsource.service.NetworkService;

import java.util.HashMap;
import java.util.Map;

import edu.bupt.ticketos.model.AddTicketsRequest;
import edu.bupt.ticketos.model.AddTrainRequest;
import edu.bupt.ticketos.protocol.Message;
import edu.bupt.ticketos.protocol.MessageType;
import edu.bupt.ticketos.model.UpdateTrainDateRequest;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
// 单元格工厂的导入
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;
import edu.bupt.ticketos.model.SeatType;

import javafx.scene.layout.Region;
import javafx.scene.layout.Priority;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import javafx.beans.property.SimpleStringProperty;
import javafx.application.Platform;
import edu.bupt.ticketos.model.TrainDTO;
import java.util.List;
import java.util.Comparator;
/**
 * 票源系统的主 UI 控制器
 */
public class MainViewController implements NetworkService.NetworkServiceInjector, NetworkService.ServerResponseListener {

  private NetworkService networkService;
  private final int clientId = (int) (Math.random() * 10000 + 10000); // 票源系统 10000+ ID

  // --- FXML 控件 (新增车次) ---
  @FXML private TextField newTrainIdInput;
  @FXML private TextField newStartStationInput;
  @FXML private TextField newEndStationInput;
  @FXML private ComboBox<SeatType> tempSeatTypeInput;  // 临时输入席别下拉框
  @FXML private TextField tempTicketNumInput;  // 临时输入数量
  @FXML private ListView<String> pendingSeatsListView; // 显示待添加的席别
  @FXML private TextField addTrainDateInput; // 新增车次的日期输入框

  // 本地缓存：存储当前正在配置的席别和数量
  private final Map<SeatType, Integer> pendingSeatMap = new HashMap<>();
  private final ObservableList<String> pendingSeatDisplayList = FXCollections.observableArrayList();

  
  // --- FXML 控件 (增加票源) ---
  @FXML private TextField existingTrainIdInput;
  @FXML private ComboBox<SeatType> existingSeatTypeInput; //下拉框
  @FXML private TextField amountToAddInput;
  @FXML private TextField addTicketsPriceInput; // [新增] 票价输入框
  // --- FXML 控件 (修改车次日期) ---
  @FXML private TextField updateDateTrainIdInput;
  @FXML private TextField newDateInput;

  @FXML private Label statusLabel;
  @FXML private ListView<String> logListView;
  
    // --- [新增] 右侧表格相关 ---
  @FXML private TableView<TrainDTO> trainStatusTable;
  @FXML private TableColumn<TrainDTO, String> dateCol;
  @FXML private TableColumn<TrainDTO, String> trainIdCol;
  @FXML private TableColumn<TrainDTO, String> routeCol;
  @FXML private TableColumn<TrainDTO, String> ticketsCol;

  // 表格数据源
  private final ObservableList<TrainDTO> trainDataList = FXCollections.observableArrayList();
  
  // 定时器
  private Timeline autoRefreshTimer;

  private final ObservableList<String> logData = FXCollections.observableArrayList();

  // [新增] 票价输入框
  @FXML private TextField tempPriceInput;

  // [新增] 暂存票价信息
  private final Map<SeatType, Double> pendingPriceMap = new HashMap<>();

  @FXML
public void initialize() {
  statusLabel.setText("票源系统 ID: " + clientId + " (未连接)");
  logListView.setItems(logData);
    // [新增] 初始化下拉框
  initSeatTypeComboBox(tempSeatTypeInput);
  initSeatTypeComboBox(existingSeatTypeInput);
  // --- [核心修改] 自定义待提交列表的显示 ---
  pendingSeatsListView.setItems(pendingSeatDisplayList);
  pendingSeatsListView.setCellFactory(param -> new ListCell<String>() {
      @Override
      protected void updateItem(String item, boolean empty) {
          super.updateItem(item, empty);
          if (empty || item == null) {
              setText(null); setGraphic(null);
          } else {
              HBox hbox = new HBox(10);
              Label label = new Label(item);
              Region spacer = new Region();
              // 让这个占位符总是尽可能地变宽，把右边的东西挤过去
              HBox.setHgrow(spacer, Priority.ALWAYS);
              Button deleteBtn = new Button("X");
              deleteBtn.setStyle("-fx-text-fill: red; -fx-background-color: transparent;");
              deleteBtn.setOnAction(e -> {
                  // 解析: "一等座: 50" -> "一等座"
                  String typeName = item.split(":")[0].trim();
                  SeatType type = SeatType.fromDisplayName(typeName);
                  pendingSeatMap.remove(type);
                  pendingPriceMap.remove(type); // [新增] 同步删除票价
                  pendingSeatDisplayList.remove(item);
              });
              hbox.getChildren().addAll(label, spacer, deleteBtn);
              setGraphic(hbox);
          }
      }
  });
    // 1. 初始化表格列绑定
        // 使用 Lambda 表达式直接从 TrainDTO 对象中提取数据
        dateCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDate()));
        trainIdCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTrainId()));
        routeCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getRoute()));
        // 这里调用我们在 DTO 里新写的 getTicketSummary 方法
        ticketsCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTicketSummary()));
        
        // 绑定数据源
        trainStatusTable.setItems(trainDataList);

        // 2. 启动 5秒 自动刷新
        startAutoRefresh();
}

    private void initSeatTypeComboBox(ComboBox<SeatType> box) {
        box.getItems().setAll(SeatType.values());
        box.setConverter(new StringConverter<SeatType>() {
            @Override
            public String toString(SeatType object) { return object == null ? "" : object.getDisplayName(); }
            @Override
            public SeatType fromString(String string) { return SeatType.fromDisplayName(string); }
        });
    }

  @Override
  public void injectNetworkService(NetworkService service) {
    this.networkService = service;
    this.networkService.setResponseListener(this);
  }

  // --- UI 按钮事件 ---

// [修改] 添加到暂存区
    @FXML
    private void handleAddSeatToBuffer() {
        SeatType type = tempSeatTypeInput.getValue();
        String numStr = tempTicketNumInput.getText().trim();
        String priceStr = tempPriceInput.getText().trim(); // [新增]

        // [新增] 检查票价
        if (type == null || numStr.isEmpty() || priceStr.isEmpty()) {
            addLog("提示: 请完整填写席别、数量和票价");
            return;
        }

        if (pendingSeatMap.containsKey(type)) {
            addLog("错误: 该席别已添加");
            return;
        }

        try {
            int num = Integer.parseInt(numStr);
            double price = Double.parseDouble(priceStr); // [新增]

            if (num <= 0 || price <= 0) {
                addLog("错误: 数量和票价必须大于0");
                return;
            }

            // 存入数量和票价
            pendingSeatMap.put(type, num);
            pendingPriceMap.put(type, price); // [新增]

            // UI 显示: "一等座: 50张 ¥180.0/张"
            pendingSeatDisplayList.add(
                type.getDisplayName() + ": " + num + "张  ¥" + price + "/张"
            );

            // 清空输入
            tempTicketNumInput.clear();
            tempPriceInput.clear(); // [新增]
            tempSeatTypeInput.setValue(null);

        } catch (NumberFormatException e) {
            addLog("错误: 数量和票价必须是有效数字");
        }
    }


    // 辅助方法：刷新 UI 列表


    // 按钮事件：发送新增车次请求
 @FXML
    private void handleAddTrain() {
        String trainId = newTrainIdInput.getText();
        String start = newStartStationInput.getText();
        String end = newEndStationInput.getText();
        String date = addTrainDateInput.getText();

        if (trainId.isEmpty() || start.isEmpty() || end.isEmpty() || date.isEmpty()) {
            addLog("错误: 新增车次失败,请填写完整信息");
            return;
        }

        if (pendingSeatMap.isEmpty()) {
            addLog("错误: 新增车次失败,请至少配置一种席别");
            return;
        }

        addLog("正在请求新增车次: " + trainId + " (" + start + "->" + end + ", " + date + ")");

        // [修改] 构造请求时传入票价
        AddTrainRequest request = new AddTrainRequest(
            trainId, start, end, date,
            new HashMap<>(pendingSeatMap),
            new HashMap<>(pendingPriceMap) // [新增]
        );

        networkService.sendMessage(new Message(clientId, MessageType.ADD_TRAIN_REQUEST, request));
        clearAddTrainInputs();
    }

// 按钮事件：发送增加票源请求
@FXML
private void handleAddTickets() {
    String trainId = existingTrainIdInput.getText();
    SeatType type = existingSeatTypeInput.getValue();
    String numStr = amountToAddInput.getText();
    String priceStr = addTicketsPriceInput.getText(); // [新增] 获取票价

    if (trainId.isEmpty() || type == null || numStr.isEmpty() || priceStr.isEmpty()) {
        addLog("错误: 请填写完整信息（车次、席别、数量、票价）");
        return;
    }

    try {
        int num = Integer.parseInt(numStr);
        double price = Double.parseDouble(priceStr); // [新增] 解析票价
        
        if (num <= 0 || price <= 0) {
            addLog("错误: 数量和票价必须大于0");
            return;
        }

        addLog("正在请求增加票源: " + trainId + " [" + type.getDisplayName() + "] +" + num + "张 (¥" + price + "/张)");
        
        // [修改] 构造请求时传入票价
        AddTicketsRequest request = new AddTicketsRequest(trainId, type, num, price);
        networkService.sendMessage(new Message(clientId, MessageType.ADD_TICKETS_REQUEST, request));
        
        // 清空输入
        existingTrainIdInput.clear();
        existingSeatTypeInput.setValue(null);
        amountToAddInput.clear();
        addTicketsPriceInput.clear(); // [新增]

    } catch (NumberFormatException e) {
        addLog("错误: 数量和票价必须是有效数字");
    }
}


  @FXML
    private void handleUpdateDate() {
        String trainId = updateDateTrainIdInput.getText();
        String date = newDateInput.getText();

        if (trainId.isEmpty() || date.isEmpty()) {
            addLog("错误: 车次ID和日期不能为空");
            return;
        }

        // 创建请求对象
        UpdateTrainDateRequest request = new UpdateTrainDateRequest(trainId, date);
        
        addLog("正在发送 [修改日期] 请求: " + trainId + " -> " + date);
        
        // 发送消息
        networkService.sendMessage(new Message(clientId, MessageType.UPDATE_TRAIN_DATE_REQUEST, request));
    }

  // --- ServerResponseListener 接口实现 ---

  @Override
  public void onServerResponse(Message msg) {
    statusLabel.setText("状态：已连接");

    switch (msg.getMsgType()) {
      case CONNECTION_SUCCESS:
        addLog("成功连接到服务器: " + msg.getPayload());
        statusLabel.setText("状态：已连接，准备就绪");
        break;

      case SOURCE_OPERATION_SUCCESS:
        addLog("操作成功: " + msg.getPayload());
        clearInputs();
        break;
        
      case SOURCE_OPERATION_FAILURE:
        addLog("操作失败: " + msg.getPayload());
        break;

      case GENERAL_ERROR:
        addLog("服务器错误: " + msg.getPayload());
        break;

      // --- [新增] 处理车次列表响应 ---
      case QUERY_ALL_TRAINS_RESPONSE:
          Object payload = msg.getPayload();
          if (payload instanceof List) {
              // 安全转换
               @SuppressWarnings("unchecked")
              List<TrainDTO> dtoList = (List<TrainDTO>) payload;
              // 更新 UI
              Platform.runLater(() -> updateTable(dtoList));
          }
          break;
        
      default:
        break;
    }
  }

  @Override
  public void onConnectionFailed(String errorMsg) {
    statusLabel.setText("状态：连接已断开");
    addLog("连接错误: " + errorMsg);
  }

  // --- 辅助方法 ---

  private void addLog(String log) {
    if (logData.size() > 100) logData.remove(0);
    logData.add("[" + java.time.LocalTime.now().toString().substring(0, 8) + "] " + log);
    logListView.scrollTo(logData.size() - 1);
  }
    private void clearAddTrainInputs() {
        newTrainIdInput.clear();
        newStartStationInput.clear();
        newEndStationInput.clear();
        addTrainDateInput.clear();
        tempSeatTypeInput.setValue(null);
        tempTicketNumInput.clear();
        tempPriceInput.clear(); // [新增]
        pendingSeatMap.clear();
        pendingPriceMap.clear(); // [新增]
        pendingSeatDisplayList.clear();
    }
    
  private void clearInputs() {
    newTrainIdInput.clear();
    newStartStationInput.clear();
    newEndStationInput.clear();
    existingTrainIdInput.clear();
    amountToAddInput.clear();
    updateDateTrainIdInput.clear();
    newDateInput.clear();
  }
    // --- 定时器逻辑 ---
    private void startAutoRefresh() {
        // 创建一个无限循环的时间轴，每5秒触发一次
        autoRefreshTimer = new Timeline(new KeyFrame(Duration.seconds(5), event -> {
            handleRefresh(); // 调用刷新方法
        }));
        autoRefreshTimer.setCycleCount(Timeline.INDEFINITE);
        autoRefreshTimer.play();
    }

    // --- 刷新动作 (按钮点击 + 定时器调用) ---
    @FXML
    private void handleRefresh() {
        // 只有连接成功才发送请求
        if (networkService != null) {
            // 发送请求，Payload 可以为空字符串
            networkService.sendMessage(new Message(clientId, MessageType.QUERY_ALL_TRAINS_REQUEST, ""));
        }
    }

    // --- 处理服务器返回的数据 ---

    // --- 更新表格并排序 ---
    private void updateTable(List<TrainDTO> newList) {
        trainDataList.clear();
        trainDataList.addAll(newList);
        
        // [核心需求] 按时间顺序排序
        trainDataList.sort(Comparator.comparing(TrainDTO::getDate)
                .thenComparing(TrainDTO::getTrainId)); // 如果时间相同，按车次号排
                
        // 可选：更新状态栏时间
        statusLabel.setText("状态: 已连接 (数据已更新)");
    }
    
    // 程序关闭时记得停止定时器，防止内存泄漏
    public void stop() {
        if (autoRefreshTimer != null) autoRefreshTimer.stop();
    }
}
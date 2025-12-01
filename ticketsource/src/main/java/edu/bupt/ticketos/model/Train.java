package edu.bupt.ticketos.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
// import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 列车数据模型
 * 包含多个席位的余票信息
 */
public class Train implements Serializable {
  private static final long serialVersionUID = 2L;

  private final String trainId; // 车次号, e.g., "G123"
  private final String startStation;
  private final String endStation;
  private String date;

  // Key: 席位类型, Value: 位图 (true=占用, false=空闲)
  private final Map<SeatType, BitSet> seatStatus = new EnumMap<>(SeatType.class);

  // 还需要记录每种席位的总票数 (用于扩容和边界检查)
  private final Map<SeatType, Integer> totalSeats = new EnumMap<>(SeatType.class);

  // [新增] 票价信息
  private final Map<SeatType, Double> seatPrices = new EnumMap<>(SeatType.class);

  public final transient ReentrantLock lock = new ReentrantLock();

  // 简单的座位号生成算法：
  // 假设每节车厢 100 个座位 (20排 * 5人)
  private static final int seatsPerCarriage = 100;
  private static final int seatsPerRow = 5;

  public Train(String trainId, String startStation, String endStation, String date) {
    this.trainId = trainId;
    this.startStation = startStation;
    this.endStation = endStation;
    this.date = date;
  }

  // --- Setters ---
  public void setDate(String date) {
    this.date = date;
  }

  // --- Getters ---
  public String getTrainId() {
    return trainId;
  }

  public String getStartStation() {
    return startStation;
  }

  public String getEndStation() {
    return endStation;
  }

  public String getDate() {
    return date;
  }

  /**
   * 【核心逻辑】尝试分配座位
   * 该方法必须在外部加锁的情况下调用，或者内部加锁（取决于你的锁策略）
   * 建议：保持你现有的 Service 层加锁逻辑，这里只负责纯粹的数据操作
   * * @return 分配到的座位列表；如果不够，返回 null 或空列表
   */
  public List<Seat> allocateSeats(SeatType type, int count) {
    BitSet status = seatStatus.get(type);
    Integer total = totalSeats.get(type);

    if (status == null || total == null)
      return null;

    List<Integer> selectedIndices = new ArrayList<>();

    // 1. 扫描 BitSet 寻找连续或不连续的空位
    // nextClearBit(i) 会返回从 i 开始的第一个 false 的索引
    int scanIndex = 0;
    while (selectedIndices.size() < count && scanIndex < total) {
      int nextFreeIndex = status.nextClearBit(scanIndex);

      if (nextFreeIndex >= total) {
        break; // 超过了总座位数 (虽然 BitSet 是无限的，但我们需要逻辑边界)
      }

      selectedIndices.add(nextFreeIndex);
      scanIndex = nextFreeIndex + 1;
    }

    // 2. 如果找够了，执行锁定并生成 DTO
    if (selectedIndices.size() == count) {
      List<Seat> result = new ArrayList<>();
      for (int index : selectedIndices) {
        status.set(index); // 【关键】设为 true (占用)

        // 动态计算：索引 -> 物理座位
        result.add(calculateSeatFromIndex(index, type));
      }
      return result;
    }

    return null; // 票不够
  }

  // --- 票务修改方法 (必须在 TicketService 的锁内调用) ---

  /**
   * 增加指定席位票数 (由票源系统调用)
   * 
   * @param seatType 席位类型
   * @param amount   增加数量
   */
  public void addTickets(SeatType seatType, int amount) {
    // 增加该类型的总座位数
    totalSeats.merge(seatType, amount, Integer::sum);
    // 确保 BitSet 初始化
    seatStatus.computeIfAbsent(seatType, k -> new BitSet());
    System.out.println("Train " + trainId + " added " + amount + " tickets for " + seatType);
  }

  /**
   * 【关键】释放/退还具体座位
   */
  public void releaseTickets(List<Seat> seatsToReturn) {
    if (seatsToReturn == null || seatsToReturn.isEmpty())
      return;

    SeatType type = seatsToReturn.get(0).getType();
    BitSet status = seatStatus.get(type);
    if (status == null)
      return;

    for (Seat seat : seatsToReturn) {
      // 这里需要 Seat 对象里把当年的 index 存着，或者逆向算回去
      // 建议：Seat 类加一个 rawIndex 字段，最方便
      status.clear(seat.getRawIndex()); // 【关键】设为 false (释放)
    }
  }

  private Seat calculateSeatFromIndex(int index, SeatType type) {
    int carriage = (index / seatsPerCarriage) + 1;
    int indexInCarriage = index % seatsPerCarriage;
    int row = (indexInCarriage / seatsPerRow) + 1;
    int colIndex = indexInCarriage % seatsPerRow;
    String colStr = switch (colIndex) {
      case 0 -> "A";
      case 1 -> "B";
      case 2 -> "C";
      case 3 -> "D";
      default -> "F";
    };

    // 这里的 Seat 只是给用户看的，不需要存状态
    return new Seat(index, carriage, row, colStr, type);
  }

  /**
   * 【新增】获取某类型座位的总容量
   * UI 需要显示 "余票/总数"
   */
  public int getTotalSeatCount(SeatType type) {
    return totalSeats.getOrDefault(type, 0);
  }

  /**
   * 【新增】获取某类型座位的余票数
   */
  public int getRemainingCount(SeatType type) {
    if (!seatStatus.containsKey(type)) return 0;
    int total = getTotalSeatCount(type);
    // BitSet.cardinality() 返回 true 的位数（即已占用数）
    int booked = seatStatus.get(type).cardinality();
    return total - booked;
  }

  /**
   * 【新增】检查第 index 个座位是否被占用
   * 用于 Canvas 绘图
   */
  public boolean isSeatBooked(SeatType type, int index) {
    if (seatStatus.containsKey(type)) {
      return seatStatus.get(type).get(index);
    }
    return false;
  }

  /**
   * 【关键】生成数据的快照
   * 这一步把 BitSet 里的状态通过计算变成了简单的 int
   */
  public TrainDTO toDTO() {
    // 1. 计算余票
    Map<String, Integer> summary = new HashMap<>();
    for (SeatType type : SeatType.values()) {
        int count = this.getRemainingCount(type);
        if (count > 0) {
            summary.put(type.getDisplayName(), count);
        }
    }
    
    // 2. [新增] 提取票价信息
    Map<String, Double> priceMap = new HashMap<>();
    for (Map.Entry<SeatType, Double> entry : seatPrices.entrySet()) {
        priceMap.put(entry.getKey().getDisplayName(), entry.getValue());
    }
    
    // 3. 组装 DTO（现在传入 5 个参数）
    return new TrainDTO(
        this.trainId,
        this.startStation + " -> " + this.endStation,
        this.date,
        summary,      // 余票数量
        priceMap      // [新增] 票价信息
    );
}

  // [新增] 设置票价
  public void setSeatPrice(SeatType type, double price) {
      seatPrices.put(type, price);
  }

  // [新增] 获取票价
  public double getSeatPrice(SeatType type) {
      return seatPrices.getOrDefault(type, 0.0);
  }

  @Override
  public String toString() {
    return "Train{" +
        "trainId='" + trainId + '\'' +
        ", seatStatus=" + seatStatus +
        ", totalSeats=" + totalSeats +
        ", date='" + date + '\'' +
        '}';
  }
}
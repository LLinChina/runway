package edu.bupt.ticketos.model;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * 订单数据模型
 */
public class Order implements Serializable {
  private static final long serialVersionUID = 3L;

  private final String orderId;
  private final int clientId;
  private final String trainId;
  private final List<Seat> seats;
  private final SeatType seatType;
  private final int numTickets;
  private OrderStatus status;
  private final Instant createdAt; // 订单创建时间，用于计算超时

  public Order(
    int clientId, 
    String trainId, 
    List<Seat> seats
    // SeatType seatType, 
    // int numTickets
  ) {
    this.orderId = UUID.randomUUID().toString();
    this.clientId = clientId;
    this.trainId = trainId;
    this.seats = seats;
    if (!seats.isEmpty()) {
        this.seatType = seats.get(0).getType();
        this.numTickets = seats.size();
    } else {
        // 异常处理
        this.seatType = SeatType.NO_SEAT;
        this.numTickets = 0;
    }
    // this.seatType = seatType;
    // this.numTickets = numTickets;
    this.status = OrderStatus.PENDING_PAYMENT; // 初始状态为待支付
    this.createdAt = Instant.now();
  }

  // --- Getters ---
  public String getOrderId() { return orderId; }
  public int getClientId() { return clientId; }
  public String getTrainId() { return trainId; }
  public SeatType getSeatType() { return seatType; }
  public int getNumTickets() { return numTickets; }
  public OrderStatus getStatus() { return status; }
  public Instant getCreatedAt() { return createdAt; }
  public List<Seat> getSeatInfo() { return seats; }


  // --- Setters ---
  public void setStatus(OrderStatus status) {
    this.status = status;
  }
}
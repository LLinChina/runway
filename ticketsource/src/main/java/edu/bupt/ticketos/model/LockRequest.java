package edu.bupt.ticketos.model;

import java.io.Serializable;

/**
 * 锁定票源请求的数据模型 (作为 Message 的 payload)
 */
public class LockRequest implements Serializable {
  private static final long serialVersionUID = 4L;
  
  private final String trainId;
  private final SeatType seatType;
  private final int numTickets;

  public LockRequest(String trainId, SeatType seatType, int numTickets) {
    this.trainId = trainId;
    this.seatType = seatType;
    this.numTickets = numTickets;
  }

  public String getTrainId() { return trainId; }
  public SeatType getSeatType() { return seatType; }
  public int getNumTickets() { return numTickets; }
}
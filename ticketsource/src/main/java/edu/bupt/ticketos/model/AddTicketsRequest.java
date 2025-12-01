package edu.bupt.ticketos.model;

import java.io.Serializable;

/**
 * 为已存在车次添加票源的请求 (作为 Message payload)
 */
public class AddTicketsRequest implements Serializable {
  private static final long serialVersionUID = 6L;

  private final String trainId;
  private final SeatType seatType;
  private final int amountToAdd;
  private final double price; // [新增] 票价

  public AddTicketsRequest(String trainId, SeatType seatType, int amountToAdd, double price) {
    this.trainId = trainId;
    this.seatType = seatType;
    this.amountToAdd = amountToAdd;
    this.price = price; // [新增]
  }

  // Getters
  public String getTrainId() { return trainId; }
  public SeatType getSeatType() { return seatType; }
  public int getAmountToAdd() { return amountToAdd; }
  public double getPrice() { return price; } // [新增]
}
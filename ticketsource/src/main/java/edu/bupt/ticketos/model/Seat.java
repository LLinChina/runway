package edu.bupt.ticketos.model;

import java.io.Serializable;

public class Seat implements Serializable {
  private final int rawIndex; // 【新增】记住自己在 BitSet 里的下标，退票时直接用
  private final int carriage;
  private final int row;
  private final String col;
  private final SeatType type;
  
  // 删掉 boolean isBooked; 
  // 删掉 book() / release() 方法;

  public Seat(int rawIndex, int carriage, int row, String col, SeatType type) {
    this.rawIndex = rawIndex;
    this.carriage = carriage;
    this.row = row;
    this.col = col;
    this.type = type;
  }

  public int getRawIndex() {
    return rawIndex;
  }

  public int getCarriage() {
    return carriage;
  }

  public int getRow() {
    return row;
  }

  public String getCol() {
    return col;
  }

  public SeatType getType() {
    return type;
  }
  
  @Override
  public String toString() {
    return String.format("%d车%d排%s", carriage, row, col);
  }
}
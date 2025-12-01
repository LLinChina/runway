package edu.bupt.ticketos.model;

import java.io.Serializable;
import java.util.Map;

/**
 * 添加新车次的请求 (作为 Message payload)
 */
public class AddTrainRequest implements Serializable {
  private static final long serialVersionUID = 5L;

  private final String trainId;
  private final String startStation;
  private final String endStation;
  private final String date;
  private final Map<SeatType, Integer> seatCapacities;
  // [新增] 席别 -> 票价 (单位:元)
  private final Map<SeatType, Double> seatPrices;

  public AddTrainRequest(String trainId, String startStation, String endStation, 
                        String date, Map<SeatType, Integer> seatCapacities, 
                        Map<SeatType, Double> seatPrices) {
      this.trainId = trainId;
      this.startStation = startStation;
      this.endStation = endStation;
      this.date = date;
      this.seatCapacities = seatCapacities;
      this.seatPrices = seatPrices; // [新增]
  }
  // Getters
  public String getTrainId() { return trainId; }
  public String getStartStation() { return startStation; }
  public String getEndStation() { return endStation; }
  public String getDate() { return date; }
  public Map<SeatType, Integer> getSeatCapacities() { return seatCapacities; }
  public Map<SeatType, Double> getSeatPrices() { return seatPrices; } // [新增]
}
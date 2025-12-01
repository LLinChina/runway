package edu.bupt.ticketos.model;

import java.io.Serializable;

public class UpdateTrainDateRequest implements Serializable {
  private static final long serialVersionUID = 7L;

  private final String trainId;
  private final String newDate;

  public UpdateTrainDateRequest(String trainId, String newDate) {
    this.trainId = trainId;
    this.newDate = newDate;
  }

  public String getTrainId() {
    return trainId;
  }

  public String getNewDate() {
    return newDate;
  }

}

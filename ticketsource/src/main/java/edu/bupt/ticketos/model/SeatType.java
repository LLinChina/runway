package edu.bupt.ticketos.model;

public enum SeatType {
  BUSINESS_CLASS("商务座"),
  FIRST_CLASS("一等座"),
  SECOND_CLASS("二等座"),
  SOFT_SLEEPER("软卧"),
  HARD_SLEEPER("硬卧"),
  NO_SEAT("无座");

  private final String displayName;

  SeatType(String displayName) {
    this.displayName = displayName;
  }

  public String getDisplayName() {
    return displayName;
  }
  
  // 方便从 UI 的下拉框字符串转回 Enum
  public static SeatType fromDisplayName(String name) {
    for (SeatType type : values()) {
      if (type.displayName.equals(name)) {
        return type;
      }
    }
    throw new IllegalArgumentException("未知的席位类型: " + name);
  }
}
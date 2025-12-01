package edu.bupt.ticketos.model;


public enum OrderStatus {
  /**
   * 待支付 (票源已锁定，等待1分钟)
   */
  PENDING_PAYMENT,
  /**
   * 已支付 (购票成功)
   */
  PAID,
  /**
   * 已主动取消
   */
  CANCELLED,
  /**
   * 已超时 (1分钟未支付)
   */
  TIMED_OUT,
  /**
   * 已退票(已支付后退款)
   */
  REFUNDED
}

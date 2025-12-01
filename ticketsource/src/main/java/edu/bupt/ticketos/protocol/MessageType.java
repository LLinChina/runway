package edu.bupt.ticketos.protocol;

/**
 * 消息类型枚举 (Message Type)
 * 定义所有客户端和服务器之间可能的操作。
 */
public enum MessageType {
  // === 客户端 -> 服务器 ===
  /**
   * 客户端请求连接 (e.g., 终端开机)
   */
  CLIENT_CONNECT_REQUEST,
  /**
   * 客户端请求断开连接
   */
  DISCONNECT,
  /**
   * (终端) 查询所有车次与余票
   */
  QUERY_TRAINS,
  /**
   * (终端) 请求锁定票源 (购票第一步)
   */
  LOCK_TICKETS_REQUEST,
  /**
   * (终端) 确认支付成功 (购票第二步)
   */
  CONFIRM_PAYMENT,
  /**
   * (终端) 主动取消订单 (待支付时)
   */
  CANCEL_ORDER_REQUEST,
  /**
   * (终端) 请求退票 (针对已支付订单)
   */
  REFUND_TICKET_REQUEST,
  /**
   * (票源) 请求新增车次
   */
  ADD_TRAIN_REQUEST,
  /**
   * (票源) 请求增加票源
   */
  ADD_TICKETS_REQUEST,
  /**
   * (票源) 请求更新车次日期
   */
  UPDATE_TRAIN_DATE_REQUEST,

  // === 服务器 -> 客户端 ===
  /**
   * 服务器确认连接成功
   */
  CONNECTION_SUCCESS,
  /**
   * 服务器返回车次与余票列表
   */
  QUERY_TRAINS_RESPONSE,
  /**
   * 服务器确认票源锁定成功 (返回订单号，开始倒计时)
   */
  LOCK_TICKETS_SUCCESS,
  /**
   * 服务器通知票源锁定失败 (如票不够)
   */
  LOCK_TICKETS_FAILURE,
  /**
   * 服务器确认购票成功 (支付完成)
   */
  ORDER_SUCCESSFUL,
  /**
   * 服务器通知订单已超时 (1分钟未支付)
   */
  ORDER_TIMEOUT,
  /**
   * 服务器通知订单已取消 (主动取消)
   */
  ORDER_CANCELLED,
  /**
   * 服务器通知退票成功
   */
  REFUND_SUCCESS,
  /**
   * 服务器通知票源操作成功
   */
  SOURCE_OPERATION_SUCCESS,
  /**
   * 服务器通知票源操作失败
   */
  SOURCE_OPERATION_FAILURE,
  /**
   * 服务器发送的通用错误消息
   */
  GENERAL_ERROR,
   // [新增] 请求获取所有车次状态
  QUERY_ALL_TRAINS_REQUEST,
  
  // [新增] 服务器返回车次状态列表 (Payload 是 List<TrainDTO>)
  QUERY_ALL_TRAINS_RESPONSE,
}

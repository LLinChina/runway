package edu.bupt.ticketos.protocol;

import java.io.Serializable;

public class Message implements Serializable {
  /**
   * 序列化版本号，用于保证序列化和反序列化的兼容性。
   */
  private static final long serialVersionUID = 1L;

  private int clientNo;       // 终端ID (来自 PDF)
  private MessageType msgType;  // 消息类型 (来自 PDF)
  private Object payload;     // 消息内容 (来自 PDF, 使用 Object 替代 String 以便传输复杂数据)

  public Message(int clientNo, MessageType msgType, Object payload) {
    this.clientNo = clientNo;
    this.msgType = msgType;
    this.payload = payload;
  }

  // Getters (Setters 可能不需要，设为不可变对象更好)
  public int getClientNo() {
    return clientNo;
  }

  public MessageType getMsgType() {
    return msgType;
  }

  public Object getPayload() {
    return payload;
  }

  @Override
  public String toString() {
    return "Message{" +
            "clientNo=" + clientNo +
            ", msgType=" + msgType +
            ", payload=" + (payload != null ? payload.toString() : "null") +
            '}';
  }
}

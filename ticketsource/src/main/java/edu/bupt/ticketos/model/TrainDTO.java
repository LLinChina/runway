package edu.bupt.ticketos.model;

import java.io.Serializable;
import java.util.Map;

public class TrainDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String trainId;
    private String route;
    private String date;
    
    // [修改] 余票信息：Key=席别, Value=数量
    private Map<String, Integer> remainingTickets;
    
    // [新增] 票价信息：Key=席别, Value=价格
    private Map<String, Double> prices;

    public TrainDTO(String trainId, String route, String date, 
                   Map<String, Integer> remainingTickets, Map<String, Double> prices) {
        this.trainId = trainId;
        this.route = route;
        this.date = date;
        this.remainingTickets = remainingTickets;
        this.prices = prices; // [新增]
    }

    // Getters
    public String getTrainId() { return trainId; }
    public String getRoute() { return route; }
    public String getDate() { return date; }
    public Map<String, Integer> getRemainingTickets() { return remainingTickets; }
    public Map<String, Double> getPrices() { return prices; } // [新增]

    // [修改] 显示格式："二等座:50张(¥150)  一等座:10张(¥280)"
    public String getTicketSummary() {
        if (remainingTickets == null || remainingTickets.isEmpty()) {
            return "无票";
        }
        StringBuilder sb = new StringBuilder();
        remainingTickets.forEach((type, count) -> {
            sb.append(type).append(":").append(count).append("张");
            // 如果有票价信息，追加显示
            if (prices != null && prices.containsKey(type)) {
                sb.append("(¥").append(String.format("%.1f", prices.get(type))).append(")");
            }
            sb.append("  ");
        });
        return sb.toString().trim();
    }
}
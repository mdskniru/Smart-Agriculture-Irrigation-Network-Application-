package com.agriculture.irrigation.dto;
import java.math.BigDecimal;
import java.util.List;
public record PrimResponse(boolean success, String startingNode, List<SelectedEdge> selectedEdges, List<AlgorithmStep> steps, BigDecimal totalMSTCost, BigDecimal totalMSTLength, List<String> visitedNodes, List<String> unreachableNodes, String status, String message) {
 public record SelectedEdge(String from, String to, BigDecimal length, BigDecimal costPerMeter, BigDecimal cost) {}
 public record AlgorithmStep(int number, String type, String from, String to, BigDecimal edgeCost, BigDecimal runningCost, BigDecimal runningLength, String message) {}
}

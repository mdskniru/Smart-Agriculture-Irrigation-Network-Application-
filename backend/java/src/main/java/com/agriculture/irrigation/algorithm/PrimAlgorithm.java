package com.agriculture.irrigation.algorithm;

import com.agriculture.irrigation.dto.PrimRequest;
import com.agriculture.irrigation.dto.PrimResponse;
import java.math.BigDecimal;
import java.util.*;

/** O(E log V) lazy Prim implementation. Monetary arithmetic stays exact using BigDecimal. */
public final class PrimAlgorithm {
 private record Edge(String from, String to, BigDecimal length, BigDecimal rate, BigDecimal weight) {}
 private final Comparator<Edge> byWeight = Comparator.comparing(Edge::weight).thenComparing(Edge::from).thenComparing(Edge::to);

 public PrimResponse run(PrimRequest request) {
  if (request == null || request.nodes() == null) throw new IllegalArgumentException("Nodes are required.");
  Map<String, PrimRequest.NodeInput> nodes = new LinkedHashMap<>();
  for (var n : request.nodes()) { if (n == null || n.id() == null || n.id().isBlank()) throw new IllegalArgumentException("Every node needs an ID."); if(nodes.putIfAbsent(n.id(), n) != null) throw new IllegalArgumentException("Duplicate node ID: " + n.id()); }
  List<PrimResponse.SelectedEdge> selected = new ArrayList<>();
  List<PrimResponse.AlgorithmStep> steps = new ArrayList<>();
  List<String> visitedOrder = new ArrayList<>();
  BigDecimal totalCost=BigDecimal.ZERO, totalLength=BigDecimal.ZERO;
  if (nodes.isEmpty()) return response(request.startNodeId(),selected,steps,totalCost,totalLength,visitedOrder,List.of(),"EMPTY","The graph has no locations.");
  String start=request.startNodeId(); if(start==null || !nodes.containsKey(start)) throw new IllegalArgumentException("Starting location does not exist.");
  Map<String,List<Edge>> adjacency=new HashMap<>(); for(String id:nodes.keySet()) adjacency.put(id,new ArrayList<>());
  Set<String> seenPairs=new HashSet<>();
  if(request.connections()!=null) for(var c:request.connections()) {
   if(c==null||c.from()==null||c.to()==null||!nodes.containsKey(c.from())||!nodes.containsKey(c.to())) throw new IllegalArgumentException("Connection references a missing location.");
   if(c.from().equals(c.to())) throw new IllegalArgumentException("Self connections are invalid.");
   if(c.length()==null||c.costPerMeter()==null||c.length().signum()<=0||c.costPerMeter().signum()<=0) throw new IllegalArgumentException("Pipeline length and cost per meter must be positive.");
   if(c.totalCost()!=null&&c.totalCost().signum()<=0) throw new IllegalArgumentException("Pipeline total cost must be positive.");
   String a=c.from().compareTo(c.to())<0?c.from():c.to(), b=a.equals(c.from())?c.to():c.from(); String pair=a+"\u0000"+b;
   if(!seenPairs.add(pair)) throw new IllegalArgumentException("Duplicate connection between " + a + " and " + b + ".");
   BigDecimal weight=c.totalCost()!=null?c.totalCost():c.length().multiply(c.costPerMeter()); Edge edge=new Edge(c.from(),c.to(),c.length(),c.costPerMeter(),weight);
   adjacency.get(c.from()).add(edge); adjacency.get(c.to()).add(new Edge(c.to(),c.from(),c.length(),c.costPerMeter(),weight));
  }
  PriorityQueue<Edge> queue=new PriorityQueue<>(byWeight); Set<String> visited=new LinkedHashSet<>(); visited.add(start);visitedOrder.add(start);
  steps.add(step(1,"START",start,null,BigDecimal.ZERO,totalCost,totalLength,"Started from "+start+"."));
  enqueue(start,adjacency,visited,queue);
  while(!queue.isEmpty() && visited.size()<nodes.size()) {
   Edge edge=queue.poll();
   if(visited.contains(edge.to())) { steps.add(step(steps.size()+1,"REJECTED",edge.from(),edge.to(),edge.weight(),totalCost,totalLength,"Rejected: destination is already connected to the tree."));continue; }
   steps.add(step(steps.size()+1,"EVALUATE",edge.from(),edge.to(),edge.weight(),totalCost,totalLength,"Evaluating minimum outgoing connection."));
   visited.add(edge.to());visitedOrder.add(edge.to());selected.add(new PrimResponse.SelectedEdge(edge.from(),edge.to(),edge.length(),edge.rate(),edge.weight()));totalCost=totalCost.add(edge.weight());totalLength=totalLength.add(edge.length());
   steps.add(step(steps.size()+1,"SELECTED",edge.from(),edge.to(),edge.weight(),totalCost,totalLength,"Selected "+edge.from()+" — "+edge.to()+"."));
   enqueue(edge.to(),adjacency,visited,queue);
  }
  List<String> unreachable=nodes.keySet().stream().filter(id->!visited.contains(id)).toList();
  String status=unreachable.isEmpty()?"COMPLETED":"DISCONNECTED";
  steps.add(step(steps.size()+1,status,start,null,BigDecimal.ZERO,totalCost,totalLength,unreachable.isEmpty()?"All locations are reachable.":"Network is disconnected; some locations cannot be reached from the start."));
  return response(start,selected,steps,totalCost,totalLength,visitedOrder,unreachable,status,unreachable.isEmpty()?"Minimum spanning tree completed.":"Minimum spanning tree covers only the reachable component.");
 }
 private void enqueue(String id,Map<String,List<Edge>> adjacency,Set<String> visited,PriorityQueue<Edge> queue){for(Edge e:adjacency.get(id))if(!visited.contains(e.to()))queue.offer(e);}
 private PrimResponse.AlgorithmStep step(int n,String type,String from,String to,BigDecimal edge,BigDecimal total,BigDecimal length,String message){return new PrimResponse.AlgorithmStep(n,type,from,to,edge,total,length,message);}
 private PrimResponse response(String start,List<PrimResponse.SelectedEdge> edges,List<PrimResponse.AlgorithmStep> steps,BigDecimal cost,BigDecimal length,List<String> visited,List<String> unreachable,String status,String message){return new PrimResponse(true,start,edges,steps,cost,length,visited,unreachable,status,message);}
}

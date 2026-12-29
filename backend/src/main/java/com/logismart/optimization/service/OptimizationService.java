package com.logismart.optimization.service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class OptimizationService {
 private final JdbcTemplate jdbc;
 public OptimizationService(JdbcTemplate jdbc){this.jdbc=jdbc;}

 public List<Map<String,Object>> orders(int limit){
  return jdbc.queryForList("SELECT order_id AS orderId,origin_hub AS originHub,destination_zone AS destinationZone,package_weight_kg AS weightKg,priority,required_vehicle_type AS requiredVehicleType,existing_planned_distance_km AS baselineKm FROM delivery_orders ORDER BY order_id LIMIT ?",limit);
 }

 public Map<String,Object> dashboard(){
  Map<String,Object> m=new LinkedHashMap<>();
  m.put("orderCount",jdbc.queryForObject("SELECT COUNT(*) FROM delivery_orders",Integer.class));
  m.put("vehicleCount",jdbc.queryForObject("SELECT COUNT(*) FROM vehicle_master",Integer.class));
  m.put("availableVehicles",jdbc.queryForObject("SELECT COUNT(*) FROM vehicle_master WHERE availability='Available'",Integer.class));
  m.put("baselineDistanceKm",jdbc.queryForObject("SELECT ROUND(SUM(existing_planned_distance_km),2) FROM delivery_orders",Double.class));
  m.put("averageDelayMin",jdbc.queryForObject("SELECT ROUND(AVG(delay_min),2) FROM delivery_orders",Double.class));
  m.put("onTimeRatePct",jdbc.queryForObject("SELECT ROUND(100*SUM(delivery_status='On Time')/COUNT(*),2) FROM delivery_orders",Double.class));
  return m;
 }

 public Map<String,Object> optimize(){
  List<Map<String,Object>> os=jdbc.queryForList("SELECT * FROM delivery_orders ORDER BY CASE priority WHEN 'High' THEN 1 WHEN 'Medium' THEN 2 ELSE 3 END,package_weight_kg DESC,order_id");
  List<Map<String,Object>> fleet=jdbc.queryForList("SELECT * FROM vehicle_master WHERE availability='Available' ORDER BY vehicle_id");
  Map<String,Double> dm=new HashMap<>();
  jdbc.query("SELECT from_location,to_location,distance_km FROM zone_distance_matrix",
    rs->{dm.put(rs.getString(1)+"|"+rs.getString(2),rs.getDouble(3));});
  Map<String,Integer> loads=new HashMap<>();
  List<Map<String,Object>> out=new ArrayList<>(),unallocated=new ArrayList<>();
  double baseKm=0,optKm=0,baseCost=0,optCost=0;
  int allocated=0;
  for(Map<String,Object> o:os){
   String orderId=(String)o.get("order_id"),hub=(String)o.get("origin_hub"),zone=(String)o.get("destination_zone"),type=(String)o.get("required_vehicle_type");
   double weight=((Number)o.get("package_weight_kg")).doubleValue(),bkm=((Number)o.get("existing_planned_distance_km")).doubleValue();
   baseKm+=bkm;
   double rate=rateFor(type,fleet);
   baseCost+=bkm*rate;
   String reason=null;
   if(hub==null||zone==null||type==null||weight<=0) reason="Missing or invalid required order fields";
   else if(!dm.containsKey(hub+"|"+zone)) reason="Missing hub-to-zone distance";
   List<Map<String,Object>> candidates=reason==null?fleet.stream()
      .filter(v->hub.equals(v.get("hub"))&&type.equals(v.get("vehicle_type"))
       &&((Number)v.get("capacity_kg")).doubleValue()>=weight).toList():List.of();
   Map<String,Object> v=candidates.stream()
      .min(Comparator.comparingInt((Map<String,Object>x)->loads.getOrDefault((String)x.get("vehicle_id"),0))
      .thenComparing(x->(String)x.get("vehicle_id"))).orElse(null);
   if(v==null && reason==null) reason="No available vehicle matches hub, required type and package capacity";
   if(reason!=null){
    Map<String,Object> bad=new LinkedHashMap<>();bad.put("orderId",orderId);bad.put("reason",reason);unallocated.add(bad);continue;
   }
   double km=dm.get(hub+"|"+zone),vehicleRate=((Number)v.get("cost_per_km_inr")).doubleValue();
   allocated++;String vid=(String)v.get("vehicle_id");loads.merge(vid,1,Integer::sum);
   optKm+=km;optCost+=km*vehicleRate;
   Map<String,Object>a=new LinkedHashMap<>();
   a.put("orderId",orderId);a.put("hub",hub);a.put("zone",zone);a.put("priority",o.get("priority"));
   a.put("vehicleId",vid);a.put("vehicleType",type);a.put("weightKg",weight);
   a.put("baselineKm",bkm);a.put("optimizedKm",km);a.put("estimatedCostInr",r(km*vehicleRate));out.add(a);
  }
  Map<String,Object> z=new LinkedHashMap<>();
  z.put("totalOrders",os.size());z.put("allocatedOrders",allocated);z.put("allocationRatePct",r(100.0*allocated/Math.max(1,os.size())));
  z.put("baselineDistanceKm",r(baseKm));z.put("optimizedDistanceKm",r(optKm));z.put("distanceReductionPct",r(100*(baseKm-optKm)/Math.max(1,baseKm)));
  z.put("baselineEstimatedCostInr",r(baseCost));z.put("optimizedEstimatedCostInr",r(optCost));z.put("costReductionPct",r(100*(baseCost-optCost)/Math.max(1,baseCost)));
  z.put("unallocatedOrders",unallocated.size());z.put("unallocatedDetails",unallocated);
  z.put("assumption","One order is one dispatch assignment. Vehicles can complete multiple dispatch cycles. Capacity is checked per order; max working minutes are not modelled as a shift schedule.");
  z.put("assignments",out);return z;
 }
 private double rateFor(String type,List<Map<String,Object>> fleet){
  return fleet.stream().filter(v->type!=null&&type.equals(v.get("vehicle_type"))).mapToDouble(v->((Number)v.get("cost_per_km_inr")).doubleValue()).findFirst().orElse(0);
 }
 private double r(double x){return Math.round(x*100.0)/100.0;}
}

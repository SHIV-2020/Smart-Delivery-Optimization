package com.logismart.optimization.controller;
import com.logismart.optimization.service.OptimizationService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api") @CrossOrigin(origins="http://localhost:5174")
public class ApiController {
 private final OptimizationService service;
 public ApiController(OptimizationService service){this.service=service;}
 @GetMapping("/health") public Map<String,String> health(){return Map.of("status","UP","service","LogiSmart API");}
 @GetMapping("/dashboard") public Map<String,Object> dashboard(){return service.dashboard();}
 @GetMapping("/orders") public Object orders(@RequestParam(defaultValue="100") int limit){return service.orders(Math.min(Math.max(limit,1),500));}
 @PostMapping("/optimize") public Map<String,Object> optimize(){return service.optimize();}
}

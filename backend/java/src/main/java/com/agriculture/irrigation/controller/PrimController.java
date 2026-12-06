package com.agriculture.irrigation.controller;

import com.agriculture.irrigation.dto.PrimRequest;
import com.agriculture.irrigation.dto.PrimResponse;
import com.agriculture.irrigation.service.PrimService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping(path = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
public class PrimController {
    private final PrimService service;

    public PrimController(PrimService service) {
        this.service = service;
    }

    @PostMapping(path = "/prim", consumes = MediaType.APPLICATION_JSON_VALUE)
    public PrimResponse run(@RequestBody PrimRequest request) {
        return service.run(request);
    }

    @GetMapping("/health")
    public java.util.Map<String, String> health() {
        return java.util.Map.of("status", "UP", "algorithm", "Prim O(E log V)");
    }
}

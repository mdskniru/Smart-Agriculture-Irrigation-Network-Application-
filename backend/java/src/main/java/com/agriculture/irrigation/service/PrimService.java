package com.agriculture.irrigation.service;

import com.agriculture.irrigation.algorithm.PrimAlgorithm;
import com.agriculture.irrigation.dto.PrimRequest;
import com.agriculture.irrigation.dto.PrimResponse;
import org.springframework.stereotype.Service;

@Service
public class PrimService {
    private final PrimAlgorithm algorithm = new PrimAlgorithm();

    public PrimResponse run(PrimRequest request) {
        return algorithm.run(request);
    }
}

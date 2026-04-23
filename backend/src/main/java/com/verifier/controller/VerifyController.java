package com.verifier.controller;

import com.verifier.dto.VerifyRequest;
import com.verifier.dto.VerifyResponse;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // Allows React frontend to communicate with backend
public class VerifyController {

    @PostMapping("/verify")
    public VerifyResponse verifyContract(@RequestBody VerifyRequest request) {
        com.verifier.engine.VerificationEngine engine = new com.verifier.engine.VerificationEngine();
        VerifyResponse response = engine.verify(request.getContractCode());
        
        String pdf = com.verifier.pdf.PdfGenerator.generatePdfBase64(response);
        response.setPdfBase64(pdf);
        
        return response;
    }
}

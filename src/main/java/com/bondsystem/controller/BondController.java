package com.bondsystem.controller;

import com.bondsystem.dto.BondRequest;
import com.bondsystem.dto.BondResponse;
import com.bondsystem.dto.MessageResponse;
import com.bondsystem.service.BondService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/bonds")
public class BondController {
    
    @Autowired
    private BondService bondService;
    
    @PostMapping
    public ResponseEntity<BondResponse> createBond(@Valid @RequestBody BondRequest request) {
        BondResponse response = bondService.createBond(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping
    public ResponseEntity<List<BondResponse>> getAllBonds() {
        List<BondResponse> bonds = bondService.getAllBonds();
        return ResponseEntity.ok(bonds);
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<Map<String, Object>> getBondsByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<BondResponse> bondsPage = bondService.getBondsByStatus(status, page, size);
        
        Map<String, Object> response = new HashMap<>();
        response.put("bonds", bondsPage.getContent());
        response.put("currentPage", bondsPage.getNumber());
        response.put("totalItems", bondsPage.getTotalElements());
        response.put("totalPages", bondsPage.getTotalPages());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<BondResponse> getBondById(@PathVariable Long id) {
        BondResponse bond = bondService.getBondById(id);
        return ResponseEntity.ok(bond);
    }
    
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<BondResponse>> getBondsByEmployeeId(@PathVariable Long employeeId) {
        List<BondResponse> bonds = bondService.getBondsByEmployeeId(employeeId);
        return ResponseEntity.ok(bonds);
    }
    
    @PutMapping("/{id}/status")
    public ResponseEntity<BondResponse> updateBondStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        BondResponse response = bondService.updateBondStatus(id, status);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{id}/document")
    public ResponseEntity<MessageResponse> uploadBondDocument(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        String filename = bondService.uploadBondDocument(id, file);
        return ResponseEntity.ok(new MessageResponse("File uploaded successfully: " + filename));
    }
    
    @GetMapping("/{id}/document")
    public ResponseEntity<byte[]> downloadBondDocument(@PathVariable Long id) {
        byte[] document = bondService.downloadBondDocument(id);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "bond_document_" + id + ".pdf");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(document);
    }
    
    @GetMapping("/upcoming-expiries")
    public ResponseEntity<List<BondResponse>> getUpcomingExpiries(
            @RequestParam(defaultValue = "10") int limit) {
        List<BondResponse> bonds = bondService.getUpcomingExpiries(limit);
        return ResponseEntity.ok(bonds);
    }
}

package com.example.todo.wallet;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/wallet")
@Profile("fabric")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    
    @PostMapping("/init")
    public ResponseEntity<Map<String, String>> initWallet() {
        try {
            walletService.initializeWallet();
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Wallet initialized successfully");
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            Map<String, String> error = new HashMap<>();
            error.put("status", "error");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    
    @GetMapping("/identities")
    public ResponseEntity<Map<String, Object>> listIdentities() {
        try {
            Map<String, Object> response = new HashMap<>();
            response.put("identities", walletService.listIdentities());
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", "error");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }
    
    
    @GetMapping("/identities/{label}/exists")
    public ResponseEntity<Map<String, Object>> checkIdentity(@PathVariable String label) {
        try {
            Map<String, Object> response = new HashMap<>();
            response.put("label", label);
            response.put("exists", walletService.identityExists(label));
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", "error");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }
    

    
    @PostMapping("/identities")
    public ResponseEntity<Map<String, String>> addIdentity(
            @RequestParam String label,
            @RequestParam String certificate,
            @RequestParam String privateKey) {
        try {
            walletService.addIdentity(label, certificate, privateKey);
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Identity '" + label + "' added successfully");
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            Map<String, String> error = new HashMap<>();
            error.put("status", "error");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    
    @DeleteMapping("/identities/{label}")
    public ResponseEntity<Map<String, String>> removeIdentity(@PathVariable String label) {
        try {
            walletService.removeIdentity(label);
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Identity '" + label + "' removed successfully");
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            Map<String, String> error = new HashMap<>();
            error.put("status", "error");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    
    @DeleteMapping("/clear")
    public ResponseEntity<Map<String, String>> clearWallet() {
        try {
            walletService.clearWallet();
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Wallet cleared successfully");
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            Map<String, String> error = new HashMap<>();
            error.put("status", "error");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }
}



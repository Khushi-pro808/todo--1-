package com.example.todo.wallet;

import org.hyperledger.fabric.gateway.Identities;
import org.hyperledger.fabric.gateway.Identity;
import org.hyperledger.fabric.gateway.Wallet;
import org.hyperledger.fabric.gateway.Wallets;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;

@Service
@Profile("fabric")
public class WalletService {

    @Value("${fabric.walletPath}")
    private String walletPath;

    @Value("${fabric.identityName}")
    private String identityName;

    
    public Wallet getWallet() throws IOException {
        Path walletDirectory = Paths.get(walletPath);
        
       
        if (!Files.exists(walletDirectory)) {
            Files.createDirectories(walletDirectory);
        }
        
        return Wallets.newFileSystemWallet(walletDirectory);
    }

    
    public boolean identityExists(String label) throws IOException {
        Wallet wallet = getWallet();
        return wallet.get(label) != null;
    }

    
    public void addIdentity(String label, String certificate, String privateKey) throws IOException {
        Wallet wallet = getWallet();
        
       
        if (wallet.get(label) != null) {
            throw new RuntimeException("Identity '" + label + "' already exists in wallet");
        }
        
        try {
           
            X509Certificate cert = readCertificate(certificate);
            PrivateKey privKey = readPrivateKey(privateKey);
            
            Identity identity = Identities.newX509Identity("Org1MSP", cert, privKey);
            wallet.put(label, identity);
        } catch (Exception e) {
            throw new IOException("Error adding identity to wallet: " + e.getMessage(), e);
        }
    }

   
    public void removeIdentity(String label) throws IOException {
        Wallet wallet = getWallet();
        
        if (wallet.get(label) == null) {
            throw new RuntimeException("Identity '" + label + "' not found in wallet");
        }
        
        wallet.remove(label);
    }

    
    public java.util.Set<String> listIdentities() throws IOException {
        Wallet wallet = getWallet();
        return wallet.list();
        
    }

   
    public Identity getIdentity(String label) throws IOException {
        Wallet wallet = getWallet();
        return wallet.get(label);
    }

    
    private X509Certificate readCertificate(String certificatePEM) throws Exception {
        java.security.cert.CertificateFactory certFactory = 
            java.security.cert.CertificateFactory.getInstance("X.509");
        
        String cleanPEM = certificatePEM
            .replace("-----BEGIN CERTIFICATE-----", "")
            .replace("-----END CERTIFICATE-----", "")
            .replaceAll("\\s", "");
        
        byte[] decodedCert = java.util.Base64.getDecoder().decode(cleanPEM);
        java.io.ByteArrayInputStream bais = new java.io.ByteArrayInputStream(decodedCert);
        
        return (X509Certificate) certFactory.generateCertificate(bais);
    }

    
    private PrivateKey readPrivateKey(String privateKeyPEM) throws Exception {
        String cleanPEM = privateKeyPEM
            .replace("-----BEGIN PRIVATE KEY-----", "")
            .replace("-----END PRIVATE KEY-----", "")
            .replaceAll("\\s", "");
        
        byte[] decodedKey = java.util.Base64.getDecoder().decode(cleanPEM);
        
        java.security.spec.PKCS8EncodedKeySpec keySpec = 
            new java.security.spec.PKCS8EncodedKeySpec(decodedKey);
        java.security.KeyFactory keyFactory = java.security.KeyFactory.getInstance("EC");
        
        return keyFactory.generatePrivate(keySpec);
    }

    
    public void initializeWallet() throws IOException {
        Wallet wallet = getWallet();
        
        // Add default admin identity if it doesn't exist
        if (wallet.get("admin") == null) {
            addDefaultAdminIdentity();
        }
    }

    
    private void addDefaultAdminIdentity() throws IOException {
        
        try {
           
            String certPath = System.getenv("FABRIC_ADMIN_CERT_PATH");
            String keyPath = System.getenv("FABRIC_ADMIN_KEY_PATH");
            
            if (certPath != null && keyPath != null) {
                String certificate = new String(Files.readAllBytes(Paths.get(certPath)));
                String privateKey = new String(Files.readAllBytes(Paths.get(keyPath)));
                addIdentity("admin", certificate, privateKey);
            }
        } catch (Exception e) {
           
            System.out.println("Warning: Could not load admin identity: " + e.getMessage());
        }
    }


    public void clearWallet() throws IOException {
        Wallet wallet = getWallet();
        for (String label : wallet.list()) {
            wallet.remove(label);
        }
    }
}

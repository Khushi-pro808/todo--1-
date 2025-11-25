package com.example.todo.fabric;

import org.hyperledger.fabric.gateway.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
@Profile("fabric")
public class FabricConfig {

    @Value("${fabric.networkConfigPath}")
    private String networkConfigPath;

    @Value("${fabric.walletPath}")
    private String walletPath;

    @Value("${fabric.identityName}")
    private String identityName;

    @Value("${fabric.channelName}")
    private String channelName;

    @Value("${fabric.chaincodeName}")
    private String chaincodeName;

    @Bean
    public Gateway gateway() throws IOException {
        // Load a file system based wallet for managing identities
        Path walletDirectory = Paths.get(walletPath);
        Wallet wallet = Wallets.newFileSystemWallet(walletDirectory);

        // Load connection profile
        Path networkConfigFile = Paths.get(networkConfigPath);
        Gateway.Builder builder = Gateway.createBuilder()
                .identity(wallet, identityName)
                .networkConfig(networkConfigFile);

        return builder.connect();
    }

    @Bean
    public Network network(Gateway gateway) {
        return gateway.getNetwork(channelName);
    }

    @Bean
    public Contract contract(Network network) {
        return network.getContract(chaincodeName);
    }
}
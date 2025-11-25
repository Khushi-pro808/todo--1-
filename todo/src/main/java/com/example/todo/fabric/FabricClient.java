package com.example.todo.fabric;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.hyperledger.fabric.gateway.Contract;
import org.hyperledger.fabric.gateway.ContractException;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeoutException;

@Component
@Profile("fabric")
public class FabricClient {
    private final Contract contract;
    private final ObjectMapper objectMapper;

    public FabricClient(Contract contract) {
        this.contract = contract;
        this.objectMapper = new ObjectMapper();
    }

    public byte[] submitTransaction(String function, Object... args) throws ContractException, TimeoutException, InterruptedException {
        String[] stringArgs = new String[args.length];
        for (int i = 0; i < args.length; i++) {
            try {
                if (args[i] instanceof String) {
                    stringArgs[i] = (String) args[i];
                } else {
                    stringArgs[i] = objectMapper.writeValueAsString(args[i]);
                }
            } catch (Exception e) {
                throw new RuntimeException("Error serializing argument " + i, e);
            }
        }
        return contract.submitTransaction(function, stringArgs);
    }

    public byte[] evaluateTransaction(String function, Object... args) throws ContractException {
        String[] stringArgs = new String[args.length];
        for (int i = 0; i < args.length; i++) {
            try {
                if (args[i] instanceof String) {
                    stringArgs[i] = (String) args[i];
                } else {
                    stringArgs[i] = objectMapper.writeValueAsString(args[i]);
                }
            } catch (Exception e) {
                throw new RuntimeException("Error serializing argument " + i, e);
            }
        }
        return contract.evaluateTransaction(function, stringArgs);
    }

    public <T> T submitAndUnmarshal(Class<T> type, String function, Object... args) throws ContractException, TimeoutException, InterruptedException {
        byte[] result = submitTransaction(function, args);
        try {
            return objectMapper.readValue(new String(result, StandardCharsets.UTF_8), type);
        } catch (Exception e) {
            throw new RuntimeException("Error deserializing response to " + type.getName(), e);
        }
    }

    public <T> T evaluateAndUnmarshal(Class<T> type, String function, Object... args) throws ContractException {
        byte[] result = evaluateTransaction(function, args);
        try {
            return objectMapper.readValue(new String(result, StandardCharsets.UTF_8), type);
        } catch (Exception e) {
            throw new RuntimeException("Error deserializing response to " + type.getName(), e);
        }
    }
}
package com.example.todo.fabric;

import com.example.todo.entity.Block;
import com.example.todo.service.BlockService;
import org.hyperledger.fabric.gateway.ContractException;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeoutException;

@Service
@Profile("fabric")
public class FabricBlockServiceImpl implements BlockService {

    private final FabricClient fabricClient;

    public FabricBlockServiceImpl(FabricClient fabricClient) {
        this.fabricClient = fabricClient;
    }

    @Override
    public Block appendBlock(String operation, Long taskId, String data) {
        try {
            return fabricClient.submitAndUnmarshal(Block.class, "appendBlock", operation, taskId.toString(), data);
        } catch (ContractException | TimeoutException | InterruptedException e) {
            throw new RuntimeException("Error appending block to blockchain", e);
        }
    }

    @Override
    public List<Block> getAllBlocks() {
        try {
            return Arrays.asList(fabricClient.evaluateAndUnmarshal(Block[].class, "getAllBlocks"));
        } catch (ContractException e) {
            throw new RuntimeException("Error fetching blocks from blockchain", e);
        }
    }
}
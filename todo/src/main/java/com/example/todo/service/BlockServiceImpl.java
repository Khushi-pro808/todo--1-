package com.example.todo.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Formatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.todo.entity.Block;
import com.example.todo.repository.BlockRepository;

@Service
public class BlockServiceImpl implements BlockService {

    @Autowired
    private final BlockRepository blockRepository;

    public BlockServiceImpl(BlockRepository blockRepository) {
        this.blockRepository = blockRepository;
    }

    @Override
    public Block appendBlock(String operation, Long taskId, String data) {
        String previousHash = "";
        List<Block> all = blockRepository.findAll();
        if (!all.isEmpty()) {
            Block last = all.get(all.size() - 1);
            previousHash = last.getHash();
        }
        String content = operation + "|" + taskId + "|" + data + "|" + previousHash + "|" + System.currentTimeMillis();
        String hash = sha256(content);
        Block block = new Block(operation, taskId, data, previousHash, hash);
        return blockRepository.save(block);
    }

    @Override
    public List<Block> getAllBlocks() {
        return blockRepository.findAll();
    }

    private String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return byteArray2Hex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    private String byteArray2Hex(byte[] bytes) {
        Formatter formatter = new Formatter();
        for (byte b : bytes) {
            formatter.format("%02x", b);
        }
        String res = formatter.toString();
        formatter.close();
        return res;
    }
}

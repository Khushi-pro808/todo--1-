package com.example.todo.service;

import java.util.List;

import com.example.todo.entity.Block;

public interface BlockService {
    Block appendBlock(String operation, Long taskId, String data);
    List<Block> getAllBlocks();
}

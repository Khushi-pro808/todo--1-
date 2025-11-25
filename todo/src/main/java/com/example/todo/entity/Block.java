package com.example.todo.entity;

import java.time.Instant;

import org.hyperledger.fabric.contract.annotation.DataType;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.j2objc.annotations.Property;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@DataType()
@Table(name="block")
public class Block {

    @Id
    @Property
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Property
    private String timestamp;
    @Property
    private String operation;
    @Property
    private Long taskId;
    @Property
    private String data;
    @Property
    private String previousHash;
    @Property
    private String hash;

    public Block() {
        this.timestamp = Long.toString(Instant.now().toEpochMilli());
    }
    

    public Block(@JsonProperty String operation,@JsonProperty Long taskId,@JsonProperty String data,@JsonProperty String previousHash,@JsonProperty String hash) {
        this.timestamp = Long.toString(Instant.now().toEpochMilli());
        this.operation = operation;
        this.taskId = taskId;
        this.data = data;
        this.previousHash = previousHash;
        this.hash = hash;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getPreviousHash() {
        return previousHash;
    }

    public void setPreviousHash(String previousHash) {
        this.previousHash = previousHash;
    }

    public String getHash() {
        return hash;
    }

    public void setHash(String hash) {
        this.hash = hash;
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Block block = (Block) o;

        if (id != null ? !id.equals(block.id) : block.id != null) return false;
        if (timestamp != null ? !timestamp.equals(block.timestamp) : block.timestamp != null) return false;
        if (operation != null ? !operation.equals(block.operation) : block.operation != null) return false;
        if (taskId != null ? !taskId.equals(block.taskId) : block.taskId != null) return false;
        if (data != null ? !data.equals(block.data) : block.data != null) return false;
        if (previousHash != null ? !previousHash.equals(block.previousHash) : block.previousHash != null) return false;
        return hash != null ? hash.equals(block.hash) : block.hash == null;
    }
    @Override
    public int hashCode() {
        int result = id != null ? id.hashCode() : 0;
        result = 31 * result + (timestamp != null ? timestamp.hashCode() : 0);
        result = 31 * result + (operation != null ? operation.hashCode() : 0);
        result = 31 * result + (taskId != null ? taskId.hashCode() : 0);
        result = 31 * result + (data != null ? data.hashCode() : 0);
        result = 31 * result + (previousHash != null ? previousHash.hashCode() : 0);
        result = 31 * result + (hash != null ? hash.hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "Block{" +
                "id=" + id +
                ", timestamp='" + timestamp + '\'' +
                ", operation='" + operation + '\'' +
                ", taskId=" + taskId +
                ", data='" + data + '\'' +
                ", previousHash='" + previousHash + '\'' +
                ", hash='" + hash + '\'' +
                '}';
    }

}

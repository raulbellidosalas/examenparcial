package org.example.domain;
import java.time.LocalDateTime;
public class TraceabilityRecord {
    private String lotNumber;
    private PurchaseRequest request;
    private LocalDateTime createdAt;
    public TraceabilityRecord(String lotNumber, PurchaseRequest request) {
        this.lotNumber = lotNumber;
        this.request = request;
        this.createdAt = LocalDateTime.now();
    }
    public String getLotNumber() { return lotNumber; }
}
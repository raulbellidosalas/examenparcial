package org.example.domain;
public class EcologicalProduct {
    private String id;
    private int stock;
    private int minWholesaleQuantity;
    private Producer producer;
    public EcologicalProduct(String id, int stock, int minWholesaleQuantity, Producer producer) {
        this.id = id;
        this.stock = stock;
        this.minWholesaleQuantity = minWholesaleQuantity;
        this.producer = producer;
    }
    public int getStock() { return stock; }
    public int getMinWholesaleQuantity() { return minWholesaleQuantity; }
    public Producer getProducer() { return producer; }
    public void reduceStock(int quantity) { this.stock -= quantity; }
}
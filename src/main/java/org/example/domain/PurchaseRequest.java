package org.example.domain;
public class PurchaseRequest {
    private Buyer buyer;
    private EcologicalProduct product;
    private int requestedQuantity;
    public PurchaseRequest(Buyer buyer, EcologicalProduct product, int quantity) {
        this.buyer = buyer;
        this.product = product;
        this.requestedQuantity = quantity;
    }
    public Buyer getBuyer() { return buyer; }
    public EcologicalProduct getProduct() { return product; }
    public int getRequestedQuantity() { return requestedQuantity; }
}
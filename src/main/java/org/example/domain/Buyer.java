package org.example.domain;
public class Buyer extends Stakeholder {
    private AccountStatus accountStatus;
    private int infractions;
    public Buyer(String ruc, String name, AccountStatus status, int infractions) {
        super(ruc, name);
        this.accountStatus = status;
        this.infractions = infractions;
    }
    public AccountStatus getAccountStatus() { return accountStatus; }
    public void suspendAccount() { this.accountStatus = AccountStatus.SUSPENDED; }
    public int getInfractions() { return infractions; }
}
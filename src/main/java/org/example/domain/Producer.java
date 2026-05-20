package org.example.domain;
public class Producer extends Stakeholder {
    private CertificationStatus certificationStatus;
    public Producer(String ruc, String name, CertificationStatus status) {
        super(ruc, name);
        this.certificationStatus = status;
    }
    public CertificationStatus getCertificationStatus() { return certificationStatus; }
}
package com.gage.shopping.service.persistence.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@Entity(name = "invoice")
public class InvoiceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "number_invoice")
    private String numberInvoice;

    private String description;

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "create_at")
    @Temporal(TemporalType.DATE)
    private Date createAt;


    @Valid
    @JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "invoice_id")
    private List<InvoiceItemEntity> items;

    private String state;

    public InvoiceEntity(){
        items = new ArrayList<>();
    }

    public InvoiceEntity(String numberInvoice, String description, Long customerId, Date createAt, List<InvoiceItemEntity> items, String state) {
        this.numberInvoice = numberInvoice;
        this.description = description;
        this.customerId = customerId;
        this.createAt = createAt;
        this.items = items;
        this.state = state;
    }

    @PrePersist
    public void prePersist() {
        this.createAt = new Date();
    }
}

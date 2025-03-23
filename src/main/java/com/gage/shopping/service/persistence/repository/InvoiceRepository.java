package com.gage.shopping.service.persistence.repository;

import com.gage.shopping.service.persistence.entity.InvoiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvoiceRepository extends JpaRepository<InvoiceEntity,Long> {
    List<InvoiceEntity> findByCustomerId(Long customerId );
    InvoiceEntity findByNumberInvoice(String numberInvoice);
}

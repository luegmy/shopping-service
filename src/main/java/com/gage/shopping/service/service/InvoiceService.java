package com.gage.shopping.service.service;

import com.gage.shopping.service.persistence.entity.InvoiceEntity;

import java.util.List;

public interface InvoiceService {

    List<InvoiceEntity> findInvoiceAll();

   InvoiceEntity createInvoice(InvoiceEntity invoice);
   InvoiceEntity updateInvoice(InvoiceEntity invoice);
   InvoiceEntity deleteInvoice(InvoiceEntity invoice);

   InvoiceEntity getInvoice(Long id);
}

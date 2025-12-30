package com.subrutin.camunda.repository;

import java.util.Optional;

import com.subrutin.camunda.domain.PurchaseOrder;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PurchaseOrderRepository implements PanacheRepository<PurchaseOrder> {

    public Optional<PurchaseOrder> findByPoNumber(String poNumber) {
        return find("poNumber", poNumber).firstResultOptional();
    }

    public boolean existsByPoNumber(String poNumber) {
        return count("poNumber", poNumber) > 0;
    }
}

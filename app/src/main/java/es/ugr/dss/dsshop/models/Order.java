package es.ugr.dss.dsshop.models;

import java.util.List;

import kotlin.TuplesKt;

public class Order {
    private Long id;
    private String customerName;
    private List<Long> productIds;
    private double total;

    public Order(){
    }

    public Order(String customerName, List<Long> productIds, double total){
        this.customerName = customerName;
        this.productIds = productIds;
        this.total = total;
    }

    public Long getId(){
        return id;
    }

    public void setId(Long id){
        this.id = id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public List<Long> getProductIds() {
        return productIds;
    }

    public void setProductIds(List<Long> productIds) {
        this.productIds = productIds;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }
}

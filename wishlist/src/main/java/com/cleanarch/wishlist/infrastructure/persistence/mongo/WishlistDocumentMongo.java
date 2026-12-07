package com.cleanarch.wishlist.infrastructure.persistence.mongo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Document(collection = "wishlists")
public class WishlistDocumentMongo {

    @Id
    private String id;
    private String customerId;
    private Set<String> productIds;
    private Map<String, String> productNotes;

    public WishlistDocumentMongo(String id, String customerId, Set<String> productIds) {
        this.id = id;
        this.customerId = customerId;
        this.productIds = productIds;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public Set<String> getProductIds() {
        return productIds;
    }

    public void setProductIds(Set<String> productIds) {
        this.productIds = productIds;
    }

    public Map<String, String> getProductNotes() {
        return productNotes;
    }

    public void setProductNotes(Map<String, String> productNotes) {
        this.productNotes = productNotes;
    }
}

package com.cleanarch.wishlist.interfaces.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;
import java.util.Set;

public class ProductsResponseDTO {

    @JsonProperty("product_ids")
    private Set<String> productIds;

    @JsonProperty("product_notes")
    private Map<String, String> productNotes;

    public ProductsResponseDTO(Set<String> productIds, Map<String, String> productNotes) {
        this.productIds = productIds;
        this.productNotes = productNotes;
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

package com.cleanarch.wishlist.infrastructure.persistence.postgres;

import jakarta.persistence.*;

import java.util.Map;
import java.util.Set;

@Entity
@Table(name = "wishlists")
@Access(AccessType.FIELD)
public class WishlistEntityPostgres {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private String customerId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "wishlist_products", joinColumns = @JoinColumn(name = "wishlist_id"))
    @Column(name = "product_id")
    private Set<String> productIds;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "wishlist_product_notes", joinColumns = @JoinColumn(name = "wishlist_id"))
    @MapKeyColumn(name = "product_id")
    @Column(name = "note")
    private Map<String, String> productNotes;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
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

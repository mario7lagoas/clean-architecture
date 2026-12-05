package com.cleanarch.wishlist.infrastructure.persistence.h2;

import jakarta.persistence.*;

@Entity
@Table(name = "config_properties")
@Access(AccessType.FIELD)
public class ConfigPropertyEntityH2 {

    @Id
    @Column(name = "name_key", nullable = false)
    private String nameKey;

    @Column(name = "value_key", nullable = false)
    private String valueKey;

    public String getNameKey() {
        return nameKey;
    }

    public String getValueKey() {
        return valueKey;
    }
}

package com.cleanarch.wishlist.infrastructure.persistence.postgres;

import jakarta.persistence.*;

@Entity
@Table(name = "config_properties")
@Access(AccessType.FIELD)
public class ConfigProperyEntityPostgres {

    @Id
    @Column(name = "name_key", nullable = false)
    private String nameKey;

    @Column(name = "value_key", nullable = false)
    private String valueKey;

    public ConfigProperyEntityPostgres(String nameKey, String valueKey) {
        this.nameKey = nameKey;
        this.valueKey = valueKey;
    }

    public String getNameKey() {
        return nameKey;
    }

    public String getValueKey() {
        return valueKey;
    }
}

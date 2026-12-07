package com.cleanarch.wishlist.infrastructure.persistence;

import com.cleanarch.wishlist.domain.entity.Wishlist;
import com.cleanarch.wishlist.domain.vo.ProductId;
import com.cleanarch.wishlist.infrastructure.persistence.h2.WishlistEntityH2;
import com.cleanarch.wishlist.infrastructure.persistence.mongo.WishlistDocumentMongo;
import com.cleanarch.wishlist.infrastructure.persistence.postgres.WishlistEntityPostgres;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface WishlistMapper {
    WishlistMapper INSTANCE = Mappers.getMapper(WishlistMapper.class);

    //Mongo
    WishlistDocumentMongo toDocument(Wishlist wishlist);
    Wishlist toDomain(WishlistDocumentMongo wishlistDocumentMongo);

    //Postgres
    WishlistEntityPostgres toPostgresEntity(Wishlist wishlist);
    Wishlist toDomain(WishlistEntityPostgres wishlistEntityPostgres);

    //H2
    WishlistEntityH2 toH2Entity(Wishlist wishlist);
    Wishlist toDomain(WishlistEntityH2 wishlistEntityH2);

    //Metodos auxiliares para conversão Set<ProductId> para Set<String> e vice-versa
    default Set<String> map(Set<ProductId> productsIds) {
        if (productsIds == null) return Collections.emptySet();
        return productsIds.stream().map(ProductId::toString).collect(Collectors.toSet());
    }

    default Set<ProductId> mapToProductId(Set<String> productsIds) {
        if (productsIds == null) return Collections.emptySet();
        return productsIds.stream().map(ProductId::new).collect(Collectors.toSet());
    }

    default Map<String, String> mapProductNotes(Map<ProductId, String> productNotes) {
        if (productNotes == null) return Collections.emptyMap();
        return productNotes.entrySet().stream()
                .collect(Collectors.toMap(e -> e.getKey().toString(), Map.Entry::getValue));
    }

    default Map<ProductId, String> mapToProductNotes(Map<String, String> productNotes) {
        if (productNotes == null) return new HashMap<>();
        return productNotes.entrySet().stream()
                .collect(Collectors.toMap(e -> new ProductId(e.getKey()), Map.Entry::getValue));
    }
}

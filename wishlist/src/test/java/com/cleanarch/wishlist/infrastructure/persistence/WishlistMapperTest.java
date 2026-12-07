package com.cleanarch.wishlist.infrastructure.persistence;

import com.cleanarch.wishlist.domain.entity.Wishlist;
import com.cleanarch.wishlist.domain.vo.ProductId;
import com.cleanarch.wishlist.infrastructure.persistence.h2.WishlistEntityH2;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WishlistMapperTest {

    @Test
    void shouldAllowAddingNoteToWishlistMappedWithoutNotes() {
        WishlistEntityH2 entity = new WishlistEntityH2();
        entity.setCustomerId("customer-1");
        entity.setProductIds(Set.of("product-1"));
        entity.setProductNotes(null);

        Wishlist wishlist = WishlistMapper.INSTANCE.toDomain(entity);
        ProductId productId = new ProductId("product-1");
        String note = "Buy it";

        wishlist.addNoteToProduct(productId, note);

        assertEquals(note, wishlist.getNote(productId));
    }
}

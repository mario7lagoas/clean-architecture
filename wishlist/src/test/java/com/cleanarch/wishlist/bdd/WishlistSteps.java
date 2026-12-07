package com.cleanarch.wishlist.bdd;

import com.cleanarch.wishlist.application.config.WishlistPropertiesProvider;
import com.cleanarch.wishlist.application.dto.ProductsResponse;
import com.cleanarch.wishlist.application.usecase.WishlistUseCaseImpl;
import com.cleanarch.wishlist.domain.entity.Wishlist;
import com.cleanarch.wishlist.domain.repository.WishlistRepository;
import com.cleanarch.wishlist.domain.vo.ProductId;
import com.cleanarch.wishlist.infrastructure.repository.mongo.ConfigPropertyMongoSpringData;
import com.cleanarch.wishlist.infrastructure.repository.mongo.WishlistMongoSpringData;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.data.mongodb.autoconfigure.DataMongoAutoConfiguration;
import org.springframework.boot.mongodb.autoconfigure.MongoAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
@ImportAutoConfiguration(
        exclude = {
                MongoAutoConfiguration.class,
                DataMongoAutoConfiguration.class
        })
public class WishlistSteps {

    @MockitoBean
    private WishlistMongoSpringData wishlistMongoSpringData;

    @MockitoBean
    private ConfigPropertyMongoSpringData configPropertyMongoSpringData;

    private final WishlistRepository wishlistRepository = mock(WishlistRepository.class);
    private final WishlistPropertiesProvider wishlistPropertiesProvider = mock(WishlistPropertiesProvider.class);
    private final WishlistUseCaseImpl wishlistUseCase = new WishlistUseCaseImpl(wishlistRepository, wishlistPropertiesProvider);
    private Set<ProductId> wishlistProducts = new HashSet<>();
    private Map<ProductId, String> productNotesMock = new HashMap<>();
    String customerId;
    String productId;
    String note;

    @Given("wishlist is empty with id {string}")
    public void wishlistIsEmptyWithId(String customerId) {
        this.customerId = customerId;
        this.wishlistProducts.clear();

        when(wishlistRepository.findByCustomerId(customerId)).thenReturn(Optional.empty());
        assertTrue(wishlistUseCase.getAllProducts(customerId).getProductIds().isEmpty());
    }

    @When("the customer {string} adds product {string} to the wishlist")
    public void theCustomerAddsProductToTheWishlist(String customerId, String productId) {
        this.customerId = customerId;
        this.productId = productId;

        Wishlist wishlist = new Wishlist("id", customerId, wishlistProducts);

        when(wishlistRepository.findByCustomerId(customerId)).thenReturn(Optional.of(wishlist));
        when(wishlistPropertiesProvider.getMaxProducts()).thenReturn(3);

        wishlistUseCase.addProduct(customerId, productId);
        wishlistProducts.add(new ProductId(productId));
    }

    @Then("the wishlist of customer {string} should contain product {string}")
    public void thenWishlistShouldContainProduct(String customerId, String productId) {
        this.customerId = customerId;
        this.productId = productId;

        ProductsResponse productsResponse = wishlistUseCase.getAllProducts(customerId);

        assertTrue(productsResponse.getProductIds().contains(productId), "Wishlist should contain the product");
    }

    @When("the customer {string} removes product {string} from the wishlist")
    public void theCustomerRemovesProductFromTheWishlist(String customerId, String productId) {
        this.customerId = customerId;
        this.productId = productId;

        wishlistUseCase.removeProduct(customerId, productId);
        wishlistProducts.remove(new ProductId(productId));
    }

    @Then("the wishlist of customer {string} should not contain product {string}")
    public void theWishlistOfCustomerShouldNotContainProduct(String customerId, String productId) {
        this.customerId = customerId;
        this.productId = productId;

        ProductsResponse productsResponse = wishlistUseCase.getAllProducts(customerId);

        assertFalse(productsResponse.getProductIds().contains(productId), "Wishlist should not contain the product");
    }


    @Then("the customer {string} adds note {string} to product {string} into the wishlist")
    public void theCustomerAddsNoteToProductIntoTheWishlist(String customerId, String note, String productId) {
        this.customerId = customerId;
        this.note = note;
        this.productId = productId;

        Wishlist wishlist = new Wishlist("id", customerId, wishlistProducts);

        when(wishlistRepository.findByCustomerId(customerId)).thenReturn(Optional.of(wishlist));

        wishlistUseCase.addNoteToProduct(customerId, productId, note);

        productNotesMock.put(new ProductId(productId), note);
    }

    @Then("the wishlist of customer {string} should contain product {string} with note {string}")
    public void theWishlistOfCustomerShouldContainProductWith(String customerId, String productId, String note) {
        this.customerId = customerId;
        this.note = note;
        this.productId = productId;


        String noteForProduct = wishlistUseCase.getNoteForProduct(customerId, productId);
        assertEquals(note, noteForProduct);
    }
}

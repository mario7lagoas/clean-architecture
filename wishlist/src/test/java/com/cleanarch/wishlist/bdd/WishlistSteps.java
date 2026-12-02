package com.cleanarch.wishlist.bdd;

import com.cleanarch.wishlist.application.config.WishlistPropertiesProvider;
import com.cleanarch.wishlist.application.dto.ProductIdsResponse;
import com.cleanarch.wishlist.application.usecase.WishlistUseCaseImpl;
import com.cleanarch.wishlist.domain.entity.Wishlist;
import com.cleanarch.wishlist.domain.repository.WishlistRepository;
import com.cleanarch.wishlist.domain.vo.ProductId;
import com.cleanarch.wishlist.infrastructure.repository.ConfigPropertyRepository;
import com.cleanarch.wishlist.infrastructure.repository.WishlistMongoSpringData;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.data.mongodb.autoconfigure.DataMongoAutoConfiguration;
import org.springframework.boot.mongodb.autoconfigure.MongoAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
    private ConfigPropertyRepository configPropertyRepository;

    private final WishlistRepository wishlistRepository = mock(WishlistRepository.class);
    private final WishlistPropertiesProvider wishlistPropertiesProvider = mock(WishlistPropertiesProvider.class);
    private final WishlistUseCaseImpl wishlistUseCase = new WishlistUseCaseImpl(wishlistRepository, wishlistPropertiesProvider);
    private Set<ProductId> wishlistProducts = new HashSet<>();
    private String customerId;
    private String productId;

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

        ProductIdsResponse productIdsResponse = wishlistUseCase.getAllProducts(customerId);

        assertTrue(productIdsResponse.getProductIds().contains(productId), "Wishlist should contain the product");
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

        ProductIdsResponse productIdsResponse = wishlistUseCase.getAllProducts(customerId);

        assertFalse(productIdsResponse.getProductIds().contains(productId), "Wishlist should not contain the product");
    }

}

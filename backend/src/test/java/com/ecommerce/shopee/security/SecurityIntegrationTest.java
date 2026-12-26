package com.ecommerce.shopee.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import com.ecommerce.shopee.auth.role.Role;
import com.ecommerce.shopee.auth.role.type.RoleType;
import com.ecommerce.shopee.auth.role.userRole.UserRole;
import com.ecommerce.shopee.auth.security.JwtService;
import com.ecommerce.shopee.product.Product;
import com.ecommerce.shopee.product.category.Category;
import com.ecommerce.shopee.sales.order.entity.Order;
import com.ecommerce.shopee.sales.order.entity.OrderStatus;
import com.ecommerce.shopee.user.address.Address;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import com.ecommerce.shopee.user.userProfile.UserProfile;

import jakarta.persistence.EntityManager;
import jakarta.servlet.Filter;

@SpringBootTest(properties = {
        "spring.config.import=",
        "spring.datasource.url=jdbc:h2:mem:security;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "jwt.secret=security-test-only-key-with-at-least-32-bytes",
        "jwt.expiration=60000"
})
@Transactional
class SecurityIntegrationTest {
    private static final String SECRET = "security-test-only-key-with-at-least-32-bytes";
    @Autowired private WebApplicationContext context;
    @Autowired @Qualifier("springSecurityFilterChain") private Filter securityFilter;
    @Autowired private EntityManager em;
    @Autowired private JwtService jwt;
    private MockMvc mvc;
    private UserAccount customer;
    private UserAccount otherCustomer;
    private UserAccount seller;
    private UserAccount otherSeller;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(securityFilter).build();
        customer = user(RoleType.CUSTOMER);
        otherCustomer = user(RoleType.CUSTOMER);
        seller = user(RoleType.SELLER);
        otherSeller = user(RoleType.SELLER);
        em.flush();
    }

    @Test
    void validJwtAuthenticatesAndRequestAuthenticationDoesNotLeak() throws Exception {
        mvc.perform(get("/api/products").header("Authorization", bearer(customer))).andExpect(status().isOk());
        mvc.perform(get("/api/products")).andExpect(status().isUnauthorized());
    }

    @Test
    void invalidExpiredAndWronglySignedTokensAreRejected() throws Exception {
        String expired = new JwtService(SECRET, -60000).generateToken(customer.getId(), customer.getEmail());
        String wrongSignature = new JwtService("different-test-signing-key-with-at-least-32-bytes", 60000)
                .generateToken(customer.getId(), customer.getEmail());
        for (String token : new String[] {"not-a-jwt", expired, wrongSignature}) {
            mvc.perform(get("/api/products").header("Authorization", "Bearer " + token))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Test
    void disabledAndLockedAccountsCannotUsePreviouslyIssuedTokens() throws Exception {
        String token = bearer(customer);
        customer.setEnabled(false);
        em.flush();
        mvc.perform(get("/api/products").header("Authorization", token)).andExpect(status().isUnauthorized());
        customer.setEnabled(true);
        customer.setLocked(true);
        em.flush();
        mvc.perform(get("/api/products").header("Authorization", token)).andExpect(status().isUnauthorized());
    }

    @Test
    void customerCanReadOwnAddressesButNotAnotherCustomers() throws Exception {
        mvc.perform(get("/api/public/users/{id}/addresses", customer.getId())
                .header("Authorization", bearer(customer))).andExpect(status().isOk());
        mvc.perform(get("/api/public/users/{id}/addresses", otherCustomer.getId())
                .header("Authorization", bearer(customer))).andExpect(status().isForbidden());
    }

    @Test
    void customerCannotReadAnotherCustomersOrderOrChangeItsStatus() throws Exception {
        Order order = order(otherCustomer);
        mvc.perform(get("/api/orders/{id}", order.getId()).header("Authorization", bearer(customer)))
                .andExpect(status().isForbidden());
        mvc.perform(patch("/api/orders/{id}/status", order.getId()).param("status", "CANCELLED")
                .header("Authorization", bearer(customer))).andExpect(status().isForbidden());
        em.clear();
        assertEquals(OrderStatus.PENDING, em.find(Order.class, order.getId()).getStatus());
    }

    @Test
    void customerCannotUpdatePaymentsEvenWithValidJwtAndPayload() throws Exception {
        var payment = com.ecommerce.shopee.sales.payment.Payment.builder()
                .order(order(otherCustomer))
                .method(com.ecommerce.shopee.sales.payment.dto.PaymentMethod.values()[0])
                .transactionId(UUID.randomUUID().toString()).amount(BigDecimal.TEN)
                .status(com.ecommerce.shopee.sales.payment.dto.PaymentStatus.PENDING).build();
        em.persist(payment);
        em.flush();
        mvc.perform(patch("/api/payments/{id}/status", payment.getId()).header("Authorization", bearer(customer))
                .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"REFUNDED\"}"))
                .andExpect(status().isForbidden());
        em.clear();
        assertEquals(com.ecommerce.shopee.sales.payment.dto.PaymentStatus.PENDING,
                em.find(com.ecommerce.shopee.sales.payment.Payment.class, payment.getId()).getStatus());
    }

    @Test
    void customerCannotDeleteProductAndSellerCannotDeleteAnotherSellersProduct() throws Exception {
        Product product = product(seller);
        mvc.perform(delete("/api/products/{id}", product.getId()).header("Authorization", bearer(customer)))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/products/{id}", product.getId()).header("Authorization", bearer(otherSeller)))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/products/{id}", product.getId()).header("Authorization", bearer(seller)))
                .andExpect(status().isOk());
        mvc.perform(delete("/api/products/{id}", product.getId()).header("Authorization", bearer(seller)))
                .andExpect(status().isNoContent());
    }

    private String bearer(UserAccount user) {
        return "Bearer " + jwt.generateToken(user.getId(), user.getEmail());
    }

    private UserAccount user(RoleType type) {
        UserAccount user = new UserAccount();
        user.setEmail(UUID.randomUUID() + "@example.com");
        user.setPasswordHash("test-hash");
        user.setEnabled(true);
        user.setLocked(false);
        UserProfile profile = new UserProfile();
        profile.setFirstName("Security");
        profile.setLastName("Test");
        profile.setUserAccount(user);
        user.setUserProfile(profile);
        em.persist(user);
        Role role = em.createQuery("SELECT r FROM Role r WHERE r.name = :name", Role.class)
                .setParameter("name", type).getSingleResult();
        UserRole membership = new UserRole(user, role);
        em.persist(membership);
        user.getUserRoles().add(membership);
        return user;
    }

    private Product product(UserAccount owner) {
        Category category = new Category();
        category.setCategoryName("Security test");
        category.setSlug(UUID.randomUUID().toString());
        em.persist(category);
        Product product = new Product();
        product.setCategory(category);
        product.setSeller(owner);
        product.setName("Owned product");
        product.setStatus("ACTIVE");
        em.persist(product);
        em.flush();
        return product;
    }

    private Order order(UserAccount owner) {
        Address address = new Address();
        address.setUserProfile(owner.getUserProfile());
        address.setReceiverName("Security Test");
        address.setPhone("0123456789");
        address.setCountry("Malaysia");
        address.setState("Selangor");
        address.setCity("Test City");
        address.setPostcode("40000");
        address.setAddressLine1("Test Street");
        em.persist(address);
        Order order = Order.builder().user(owner).address(address).status(OrderStatus.PENDING)
                .receiverName("Security Test").phone("0123456789").city("Test City").postcode("40000")
                .addressLine1("Test Street").subtotal(BigDecimal.TEN).totalPrice(BigDecimal.TEN).build();
        em.persist(order);
        em.flush();
        return order;
    }
}

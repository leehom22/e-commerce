package com.ecommerce.shopee.user;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.hibernate.SessionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.ecommerce.shopee.support.MySqlIntegrationTestSupport;
import com.ecommerce.shopee.user.address.Address;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import com.ecommerce.shopee.user.userAccount.UserAccountRepository;
import com.ecommerce.shopee.user.userProfile.UserProfile;

import jakarta.persistence.EntityManager;

@DataJpaTest(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.generate_statistics=true"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserProfileLoadingIntegrationTest extends MySqlIntegrationTestSupport {
    @Autowired private EntityManager entityManager;
    @Autowired private UserAccountRepository repository;

    @Test
    void userListLoadsProfilesAndAddressesWithoutPerUserQueries() {
        createUser("first@example.com");
        createUser("second@example.com");
        entityManager.flush();
        entityManager.clear();
        var statistics = entityManager.getEntityManagerFactory()
                .unwrap(SessionFactory.class).getStatistics();
        statistics.clear();

        var users = repository.findAllWithProfile();
        entityManager.clear();

        assertEquals(2, users.size());
        for (var user : users) {
            assertEquals("Reader", user.getUserProfile().getFirstName());
            assertEquals(2, user.getUserProfile().getAddresses().size());
            assertEquals("Test City", user.getUserProfile().getAddresses().getFirst().getCity());
        }
        assertEquals(1, statistics.getPrepareStatementCount());
    }

    private void createUser(String email) {
        UserAccount user = new UserAccount();
        user.setEmail(email);
        user.setPasswordHash("test-hash");
        UserProfile profile = new UserProfile();
        profile.setFirstName("Reader");
        profile.setLastName("Test");
        profile.setUserAccount(user);
        user.setUserProfile(profile);
        for (int i = 0; i < 2; i++) {
            Address address = new Address();
            address.setReceiverName("Reader Test");
            address.setPhone("0123456789");
            address.setCountry("Malaysia");
            address.setState("Selangor");
            address.setCity("Test City");
            address.setPostcode("40000");
            address.setAddressLine1("Test Street " + i);
            profile.addAddress(address);
        }
        entityManager.persist(user);
    }
}

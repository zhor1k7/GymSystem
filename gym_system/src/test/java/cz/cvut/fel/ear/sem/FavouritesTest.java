package cz.cvut.fel.ear.sem;

import cz.cvut.fel.ear.sem.domain.Member;
import cz.cvut.fel.ear.sem.domain.Product;
import cz.cvut.fel.ear.sem.domain.Profile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class FavouritesTest {

    private Member testMember;
    private Product product1;
    private Product product2;
    private Product product3;

    @BeforeEach
    void setUp() {

        testMember = new Member();
        testMember.setId(1L);
        testMember.setLogin("testuser");
        testMember.setName("Test");
        testMember.setSurname("User");
        testMember.setEmail("test@example.com");
        testMember.setFavouriteProducts(new HashSet<>());

        Profile profile = new Profile();
        profile.setId(1L);
        profile.setLevel(1);
        profile.setXp(0);
        profile.setCoins(1000.0);
        profile.setMember(testMember);
        testMember.setProfile(profile);


        product1 = new Product();
        product1.setId(1L);
        product1.setName("Protein Shake");
        product1.setPrice(50.0);
        product1.setDescription("Vanilla flavor");
        product1.setLikedBy(new HashSet<>());

        product2 = new Product();
        product2.setId(2L);
        product2.setName("Energy Bar");
        product2.setPrice(30.0);
        product2.setDescription("Chocolate flavor");
        product2.setLikedBy(new HashSet<>());

        product3 = new Product();
        product3.setId(3L);
        product3.setName("Vitamin C");
        product3.setPrice(25.0);
        product3.setDescription("500mg tablets");
        product3.setLikedBy(new HashSet<>());
    }

    @Test
    void addToFavourites_AddsProductSuccessfully() {
        testMember.getFavouriteProducts().add(product1);
        product1.getLikedBy().add(testMember);

        assertTrue(testMember.getFavouriteProducts().contains(product1));
        assertTrue(product1.getLikedBy().contains(testMember));
        assertEquals(1, testMember.getFavouriteProducts().size());
    }

    @Test
    void addMultipleToFavourites_AddsAllProducts() {
        testMember.getFavouriteProducts().add(product1);
        product1.getLikedBy().add(testMember);

        testMember.getFavouriteProducts().add(product2);
        product2.getLikedBy().add(testMember);

        testMember.getFavouriteProducts().add(product3);
        product3.getLikedBy().add(testMember);

        assertEquals(3, testMember.getFavouriteProducts().size());
        assertTrue(testMember.getFavouriteProducts().contains(product1));
        assertTrue(testMember.getFavouriteProducts().contains(product2));
        assertTrue(testMember.getFavouriteProducts().contains(product3));
    }

    @Test
    void removeFromFavourites_RemovesProductSuccessfully() {
        testMember.getFavouriteProducts().add(product1);
        product1.getLikedBy().add(testMember);

        testMember.getFavouriteProducts().remove(product1);
        product1.getLikedBy().remove(testMember);

        assertFalse(testMember.getFavouriteProducts().contains(product1));
        assertFalse(product1.getLikedBy().contains(testMember));
        assertEquals(0, testMember.getFavouriteProducts().size());
    }

    @Test
    void addDuplicateToFavourites_DoesNotAddDuplicate() {
        testMember.getFavouriteProducts().add(product1);
        product1.getLikedBy().add(testMember);


        testMember.getFavouriteProducts().add(product1);

        assertEquals(1, testMember.getFavouriteProducts().size());
    }

    @Test
    void checkIfProductInFavourites_ReturnsCorrectResult() {
        testMember.getFavouriteProducts().add(product1);
        product1.getLikedBy().add(testMember);

        assertTrue(testMember.getFavouriteProducts().contains(product1));
        assertFalse(testMember.getFavouriteProducts().contains(product2));
    }

    @Test
    void clearAllFavourites_RemovesAllProducts() {
        testMember.getFavouriteProducts().add(product1);
        testMember.getFavouriteProducts().add(product2);
        product1.getLikedBy().add(testMember);
        product2.getLikedBy().add(testMember);

        testMember.getFavouriteProducts().clear();

        assertEquals(0, testMember.getFavouriteProducts().size());
        assertTrue(testMember.getFavouriteProducts().isEmpty());
    }

    @Test
    void productLikedByMultipleMembers_MaintainsBothSides() {
        Member member2 = new Member();
        member2.setId(2L);
        member2.setLogin("user2");
        member2.setFavouriteProducts(new HashSet<>());


        testMember.getFavouriteProducts().add(product1);
        product1.getLikedBy().add(testMember);

        member2.getFavouriteProducts().add(product1);
        product1.getLikedBy().add(member2);

        assertEquals(2, product1.getLikedBy().size());
        assertTrue(product1.getLikedBy().contains(testMember));
        assertTrue(product1.getLikedBy().contains(member2));
    }

    @Test
    void memberLikesMultipleProducts_ProductsKnowTheirFans() {
        testMember.getFavouriteProducts().add(product1);
        testMember.getFavouriteProducts().add(product2);
        product1.getLikedBy().add(testMember);
        product2.getLikedBy().add(testMember);

        assertEquals(2, testMember.getFavouriteProducts().size());
        assertEquals(1, product1.getLikedBy().size());
        assertEquals(1, product2.getLikedBy().size());
        assertTrue(product1.getLikedBy().contains(testMember));
        assertTrue(product2.getLikedBy().contains(testMember));
    }

    @Test
    void removeOneOfManyFavourites_OthersRemainIntact() {
        testMember.getFavouriteProducts().add(product1);
        testMember.getFavouriteProducts().add(product2);
        testMember.getFavouriteProducts().add(product3);
        product1.getLikedBy().add(testMember);
        product2.getLikedBy().add(testMember);
        product3.getLikedBy().add(testMember);

        testMember.getFavouriteProducts().remove(product2);
        product2.getLikedBy().remove(testMember);

        assertEquals(2, testMember.getFavouriteProducts().size());
        assertTrue(testMember.getFavouriteProducts().contains(product1));
        assertFalse(testMember.getFavouriteProducts().contains(product2));
        assertTrue(testMember.getFavouriteProducts().contains(product3));
    }

    @Test
    void newMember_HasEmptyFavourites() {
        Member newMember = new Member();
        newMember.setFavouriteProducts(new HashSet<>());

        assertNotNull(newMember.getFavouriteProducts());
        assertEquals(0, newMember.getFavouriteProducts().size());
        assertTrue(newMember.getFavouriteProducts().isEmpty());
    }

    @Test
    void toggleFavourite_AddsAndRemovesCorrectly() {

        testMember.getFavouriteProducts().add(product1);
        product1.getLikedBy().add(testMember);
        assertTrue(testMember.getFavouriteProducts().contains(product1));


        testMember.getFavouriteProducts().remove(product1);
        product1.getLikedBy().remove(testMember);
        assertFalse(testMember.getFavouriteProducts().contains(product1));


        testMember.getFavouriteProducts().add(product1);
        product1.getLikedBy().add(testMember);
        assertTrue(testMember.getFavouriteProducts().contains(product1));
    }
}
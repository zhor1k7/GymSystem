package cz.cvut.fel.ear.sem.controllers;

import cz.cvut.fel.ear.sem.domain.Member;
import cz.cvut.fel.ear.sem.domain.Product;
import cz.cvut.fel.ear.sem.domain.User;
import cz.cvut.fel.ear.sem.service.FavouriteService;
import cz.cvut.fel.ear.sem.service.ProductService;
import cz.cvut.fel.ear.sem.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/favourites")
public class FavouriteController {

    private final FavouriteService favouriteService;
    private final UserService userService;
    private final ProductService productService;

    public FavouriteController(FavouriteService favouriteService,
                               UserService userService,
                               ProductService productService) {
        this.favouriteService = favouriteService;
        this.userService = userService;
        this.productService = productService;
    }

    //add

    @PostMapping("/{userId}/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN') or #userId == principal.id")
    public void addToFavourites(@PathVariable Long userId,
                                @PathVariable Long productId) {

        Member member = getMember(userId);
        Product product = productService.find(productId);

        favouriteService.add(member, product);
    }

    //remov

    @DeleteMapping("/{userId}/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN') or #userId == principal.id")
    public void removeFromFavourites(@PathVariable Long userId,
                                     @PathVariable Long productId) {

        Member member = getMember(userId);
        Product product = productService.find(productId);

        favouriteService.remove(member, product);
    }

    //get

    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN') or #userId == principal.id")
    public Set<Product> getFavourites(@PathVariable Long userId) {
        Member member = getMember(userId);
        return favouriteService.getFavourites(member);
    }


    //helper
    private Member getMember(Long userId) {
        User user = userService.find(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }
        if (!(user instanceof Member)) {
            throw new IllegalArgumentException("User is not a member");
        }
        return (Member) user;
    }
}

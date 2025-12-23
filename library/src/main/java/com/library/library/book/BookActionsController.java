package com.library.library.book;

import com.library.library.book.dto.QuantityRequest;
import com.library.library.rental.Rental;
import com.library.library.rental.RentalService;
import com.library.library.sale.Sale;
import com.library.library.sale.SaleService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
public class BookActionsController {

    private final SaleService saleService;
    private final RentalService rentalService;

    public BookActionsController(SaleService saleService, RentalService rentalService) {
        this.saleService = saleService;
        this.rentalService = rentalService;
    }

    @PostMapping("/{title}/buy")
    public Sale buy(@PathVariable String title, @Valid @RequestBody QuantityRequest req, Authentication auth) {
        return saleService.buyByTitle(title, auth.getName(), req.getQuantity());
    }

    @PostMapping("/{title}/rent")
    public Rental rent(@PathVariable String title, @Valid @RequestBody QuantityRequest req, Authentication auth) {
        return rentalService.rentByTitle(title, auth.getName(), req.getQuantity());
    }

    @PostMapping("/{title}/return")
    public Rental returnBook(@PathVariable String title, @Valid @RequestBody QuantityRequest req, Authentication auth) {
        return rentalService.returnByTitle(title, auth.getName(), req.getQuantity());
    }
}

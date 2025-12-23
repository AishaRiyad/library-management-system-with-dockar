package com.library.library.book;

import com.library.library.book.dto.*;
import com.library.library.rental.RentalRepo;
import com.library.library.sale.SaleRepo;
import com.library.library.user.Role;
import com.library.library.user.User;
import com.library.library.user.UserRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock private BookRepo bookRepo;
    @Mock private UserRepo userRepo;
    @Mock private SaleRepo saleRepo;
    @Mock private RentalRepo rentalRepo;

    @InjectMocks private BookService bookService;

    @Test
    void adminCreate_success_sale() {
        CreateBookRequest req = new CreateBookRequest();
        req.setTitle("T");
        req.setAuthorName("A");
        req.setType("SALE");
        req.setSalePrice(10.0);
        req.setQuantity(5);

        User admin = new User();
        admin.setUsername("admin");
        admin.setRole(Role.ADMIN);

        when(userRepo.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(bookRepo.findByTitle("T")).thenReturn(Optional.empty());
        when(bookRepo.save(any(Book.class))).thenAnswer(i -> {
            Book b = i.getArgument(0);
            b.setId(1L);
            return b;
        });

        var res = bookService.adminCreate(req, "admin");

        assertEquals("T", res.getTitle());
        assertEquals("A", res.getAuthorName());
        assertEquals("SALE", res.getType());
        assertEquals("APPROVED", res.getStatus());
        assertEquals(5, res.getTotalQuantity());
        assertEquals(5, res.getAvailableQuantity());
        assertEquals(0, res.getSoldQuantity());
        assertEquals(0, res.getBorrowedQuantity());
        assertNotNull(res.getCreatedAtEpoch());

        verify(bookRepo).save(any(Book.class));
    }

    @Test
    void adminCreate_missingSalePriceForSale_throws() {
        CreateBookRequest req = new CreateBookRequest();
        req.setTitle("T");
        req.setAuthorName("A");
        req.setType("SALE");
        req.setSalePrice(null);
        req.setQuantity(5);

        when(userRepo.findByUsername("admin")).thenReturn(Optional.of(new User()));
        when(bookRepo.findByTitle("T")).thenReturn(Optional.empty());

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> bookService.adminCreate(req, "admin"));
        assertEquals("salePrice is required for SALE", ex.getMessage());
        verify(bookRepo, never()).save(any());
    }

    @Test
    void authorSubmit_success_pending_typeNull() {
        AuthorCreateBookRequest req = new AuthorCreateBookRequest();
        req.setTitle("T");
        req.setAuthorName("A");
        req.setQuantity(3);

        User author = new User();
        author.setUsername("au");
        author.setRole(Role.AUTHOR);

        when(userRepo.findByUsername("au")).thenReturn(Optional.of(author));
        when(bookRepo.findByTitle("T")).thenReturn(Optional.empty());
        when(bookRepo.save(any(Book.class))).thenAnswer(i -> i.getArgument(0));

        var res = bookService.authorSubmit(req, "au");

        assertEquals("PENDING", res.getStatus());
        assertNull(res.getType());
        verify(bookRepo).save(any(Book.class));
    }

    @Test
    void adminApprove_success_rent() {
        Book book = new Book();
        book.setTitle("T");
        book.setStatus(BookStatus.PENDING);


        User creator = new User();
        creator.setUsername("admin");
        book.setCreatedBy(creator);

        AdminApproveBookRequest req = new AdminApproveBookRequest();
        req.setType("RENT");
        req.setRentPrice(4.0);
        req.setQuantity(7);

        when(bookRepo.findByTitle("T")).thenReturn(Optional.of(book));
        when(bookRepo.save(any(Book.class))).thenAnswer(i -> i.getArgument(0));

        var res = bookService.adminApprove("T", req);

        assertEquals("APPROVED", res.getStatus());
        assertEquals("RENT", res.getType());
        assertEquals(7, res.getTotalQuantity());
        assertEquals(7, res.getAvailableQuantity());
        assertEquals(0, res.getBorrowedQuantity());
        assertEquals(0, res.getSoldQuantity());
    }

    @Test
    void adminUpdate_changeTitle_duplicate_throws() {
        Book book = new Book();
        book.setTitle("Old");
        book.setStatus(BookStatus.APPROVED);
        book.setCreatedBy(new User());

        AdminUpdateBookRequest req = new AdminUpdateBookRequest();
        req.setTitle("New");

        when(bookRepo.findByTitle("Old")).thenReturn(Optional.of(book));
        when(bookRepo.findByTitle("New")).thenReturn(Optional.of(new Book()));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> bookService.adminUpdate("Old", req));

        assertEquals("title already exists", ex.getMessage());
        verify(bookRepo, never()).save(any());
    }

    @Test
    void listPending_filtersPending() {
        Book b1 = new Book(); b1.setStatus(BookStatus.PENDING); b1.setTitle("P"); b1.setCreatedBy(new User());
        Book b2 = new Book(); b2.setStatus(BookStatus.APPROVED); b2.setTitle("A"); b2.setCreatedBy(new User());

        when(bookRepo.findAll()).thenReturn(List.of(b1, b2));

        var res = bookService.listPending();

        assertEquals(1, res.size());
        assertEquals("P", res.get(0).getTitle());
    }

    @Test
    void search_blank_returnsEmpty() {
        var res = bookService.search("   ");
        assertTrue(res.isEmpty());
        verifyNoInteractions(bookRepo);
    }

    @Test
    void search_returnsMappedResults() {
        Book b = new Book();
        b.setId(1L);
        b.setTitle("Robin");
        b.setAuthorName("A");
        b.setStatus(BookStatus.APPROVED);
        b.setType(BookType.SALE);
        User creator = new User();
        creator.setUsername("admin");
        b.setCreatedBy(creator);
        b.setTotalQuantity(5);
        b.setAvailableQuantity(5);
        b.setSoldQuantity(0);
        b.setBorrowedQuantity(0);
        b.setCreatedAtEpoch(1L);

        when(bookRepo.search("ro")).thenReturn(List.of(b));

        var res = bookService.search("ro");

        assertEquals(1, res.size());
        assertEquals("Robin", res.get(0).getTitle());
        assertEquals("admin", res.get(0).getCreatedByUsername());
    }
}

package com.library.library.rental;

import com.library.library.book.Book;
import com.library.library.user.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "rentals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Rental {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "book_id")
    private Book book;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "rent_price", nullable = false)
    private Double rentPrice;

    @Column(name = "rent_at_epoch", nullable = false)
    private Long rentAtEpoch;

    @Column(name = "return_at_epoch")
    private Long returnAtEpoch;

    @Column(nullable = false)
    private Boolean returned;
}

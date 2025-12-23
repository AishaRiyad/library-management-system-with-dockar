package com.library.library.book;

import com.library.library.user.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "books",
        uniqueConstraints = { @UniqueConstraint(columnNames = "title") }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150, unique = true)
    private String title;

    @Column(nullable = false, length = 100)
    private String authorName;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private BookType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookStatus status;

    @ManyToOne(optional = false)
    @JoinColumn(name = "created_by_user_id")
    private User createdBy;

    @Column(name = "sale_price")
    private Double salePrice;

    @Column(name = "rent_price")
    private Double rentPrice;

    @Column(name = "total_quantity", nullable = false)
    private Integer totalQuantity;

    @Column(name = "available_quantity", nullable = false)
    private Integer availableQuantity;

    @Column(name = "sold_quantity", nullable = false)
    private Integer soldQuantity;

    @Column(name = "borrowed_quantity", nullable = false)
    private Integer borrowedQuantity;

    @Column(name = "created_at_epoch", nullable = false)
    private Long createdAtEpoch;

    public int committedQuantity() {
        int sold = soldQuantity == null ? 0 : soldQuantity;
        int borrowed = borrowedQuantity == null ? 0 : borrowedQuantity;
        return sold + borrowed;
    }

    public void setTotalQuantitySafely(int newTotal) {
        if (newTotal < 0) throw new IllegalStateException("totalQuantity must be >= 0");
        int committed = committedQuantity();
        if (newTotal < committed) {
            throw new IllegalStateException("cannot set totalQuantity less than (sold + borrowed)");
        }
        totalQuantity = newTotal;
        availableQuantity = newTotal - committed;
    }

    public void purchase(int qty) {
        validateQty(qty);
        int available = availableQuantity == null ? 0 : availableQuantity;
        if (available < qty) throw new IllegalStateException("not enough available quantity");

        int sold = soldQuantity == null ? 0 : soldQuantity;

        availableQuantity = available - qty;
        soldQuantity = sold + qty;
    }

    public void borrow(int qty) {
        validateQty(qty);
        int available = availableQuantity == null ? 0 : availableQuantity;
        if (available < qty) throw new IllegalStateException("not enough available quantity");

        int borrowed = borrowedQuantity == null ? 0 : borrowedQuantity;

        availableQuantity = available - qty;
        borrowedQuantity = borrowed + qty;
    }

    public void returnBorrowed(int qty) {
        validateQty(qty);
        int borrowed = borrowedQuantity == null ? 0 : borrowedQuantity;
        if (borrowed < qty) throw new IllegalStateException("cannot return more than borrowed");

        int available = availableQuantity == null ? 0 : availableQuantity;

        borrowedQuantity = borrowed - qty;
        availableQuantity = available + qty;

        int total = totalQuantity == null ? 0 : totalQuantity;
        int sold = soldQuantity == null ? 0 : soldQuantity;
        int maxAvailable = total - sold;

        if (availableQuantity > maxAvailable) {
            availableQuantity = maxAvailable;
        }
    }

    private void validateQty(int qty) {
        if (qty <= 0) throw new IllegalArgumentException("quantity must be > 0");
    }
}

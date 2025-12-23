package com.library.library.rental;

import com.library.library.report.dto.TitleCountRow;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RentalRepo extends JpaRepository<Rental, Long> {

    Optional<Rental> findFirstByUser_UsernameAndBook_TitleAndReturnedFalseOrderByRentAtEpochDesc(
            String username, String title
    );


    @Query("""
           select r
           from Rental r
           where r.user.username = :username
             and r.book.title = :title
             and r.returned = false
           order by r.rentAtEpoch desc
           """)
    List<Rental> findActiveRentals(@Param("username") String username,
                                   @Param("title") String title,
                                   Pageable pageable);

    @Query("""
           select count(r)
           from Rental r
           where r.user.username = :username
             and r.book.title = :title
             and r.returned = false
           """)
    long countActiveRentals(@Param("username") String username,
                            @Param("title") String title);

    @Query("""
           select coalesce(sum(r.rentPrice), 0)
           from Rental r
           where r.rentAtEpoch between :from and :to
           """)
    Double sumIncomeBetween(@Param("from") long from, @Param("to") long to);

    @Query("""
           select count(r)
           from Rental r
           where r.rentAtEpoch between :from and :to
           """)
    Long countBetween(@Param("from") long from, @Param("to") long to);

    @Query("""
           select count(r)
           from Rental r
           where r.book.title = :title
           """)
    Long countByBookTitle(@Param("title") String title);

    @Query("""
           select max(r.rentAtEpoch)
           from Rental r
           where r.book.title = :title
           """)
    Long lastRentedAt(@Param("title") String title);

    @Query("""
           select max(r.returnAtEpoch)
           from Rental r
           where r.book.title = :title
             and r.returned = true
             and r.returnAtEpoch is not null
           """)
    Long lastReturnedAt(@Param("title") String title);

    @Query("""
           select r.book.title as title, count(r) as cnt
           from Rental r
           where r.rentAtEpoch between :from and :to
           group by r.book.title
           order by count(r) desc
           """)
    List<TitleCountRow> topRentedBetween(@Param("from") long from,
                                         @Param("to") long to,
                                         Pageable pageable);

    @Query("""
           select r.book.title as title, count(r) as cnt
           from Rental r
           group by r.book.title
           order by count(r) desc
           """)
    List<TitleCountRow> topRentedAll(Pageable pageable);
}

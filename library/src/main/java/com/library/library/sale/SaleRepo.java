package com.library.library.sale;

import com.library.library.report.dto.TitleCountRow;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SaleRepo extends JpaRepository<Sale, Long> {

    @Query("""
           select coalesce(sum(s.amount), 0)
           from Sale s
           where s.createdAtEpoch between :from and :to
           """)
    Double sumIncomeBetween(@Param("from") long from, @Param("to") long to);

    @Query("""
           select count(s)
           from Sale s
           where s.createdAtEpoch between :from and :to
           """)
    Long countBetween(@Param("from") long from, @Param("to") long to);

    @Query("""
           select count(s)
           from Sale s
           where s.book.title = :title
           """)
    Long countByBookTitle(@Param("title") String title);

    @Query("""
           select s.book.title as title, count(s) as cnt
           from Sale s
           where s.createdAtEpoch between :from and :to
           group by s.book.title
           order by count(s) desc
           """)
    List<TitleCountRow> topSoldBetween(@Param("from") long from,
                                       @Param("to") long to,
                                       Pageable pageable);

    @Query("""
           select s.book.title as title, count(s) as cnt
           from Sale s
           group by s.book.title
           order by count(s) desc
           """)
    List<TitleCountRow> topSoldAll(Pageable pageable);
}

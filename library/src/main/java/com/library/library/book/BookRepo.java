package com.library.library.book;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepo extends JpaRepository<Book, Long> {

    Optional<Book> findByTitle(String title);

    @Query("select b.title from Book b")
    List<String> findAllTitles();

    @Query("""
        select b from Book b
        where b.status = com.library.library.book.BookStatus.APPROVED
          and (
               lower(b.title) like lower(concat('%', :q, '%'))
            or lower(b.authorName) like lower(concat('%', :q, '%'))
          )
        order by b.title asc
    """)
    List<Book> search(@Param("q") String q);
}

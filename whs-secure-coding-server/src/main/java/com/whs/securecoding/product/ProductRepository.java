package com.whs.securecoding.product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Page<Product> findBySellerId(Long sellerId, Pageable pageable);

    @Query("""
            select p from Product p
            where p.status = :status
              and (:keyword is null or lower(p.name) like lower(concat('%', cast(:keyword as string), '%')))
              and (:minPrice is null or p.price >= :minPrice)
              and (:maxPrice is null or p.price <= :maxPrice)
            """)
    Page<Product> search(@Param("status") ProductStatus status,
                          @Param("keyword") String keyword,
                          @Param("minPrice") Integer minPrice,
                          @Param("maxPrice") Integer maxPrice,
                          Pageable pageable);

    @Query("""
            select p from Product p
            where (:keyword is null or lower(p.name) like lower(concat('%', cast(:keyword as string), '%')))
            """)
    Page<Product> searchAnyStatus(@Param("keyword") String keyword, Pageable pageable);
}

package com.whs.securecoding.point;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PointTransactionRepository extends JpaRepository<PointTransaction, Long> {

    @Query("""
            select t from PointTransaction t
            where t.fromUserId = :userId or t.toUserId = :userId
            order by t.createdAt desc
            """)
    Page<PointTransaction> findAllForUser(@Param("userId") Long userId, Pageable pageable);
}

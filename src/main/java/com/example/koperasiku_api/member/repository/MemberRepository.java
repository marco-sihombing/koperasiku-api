
package com.example.koperasiku_api.member.repository;

import com.example.koperasiku_api.member.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    boolean existsByNik(String nik);

    boolean existsByMemberNo(String memberNo);

    boolean existsByNikAndIdNot(String nik, Long id);

    Optional<Member> findByNik(String nik);

    Optional<Member> findByMemberNo(String memberNo);

    @Query("""
        SELECT DISTINCT m
        FROM Member m
        LEFT JOIN FETCH m.addresses
        ORDER BY m.id DESC
    """)
    List<Member> findAllWithAddress();

    @Query("""
        SELECT DISTINCT m
        FROM Member m
        LEFT JOIN FETCH m.addresses
        WHERE m.id = :id
    """)
    Optional<Member> findByIdWithAddress(@Param("id") Long id);
}

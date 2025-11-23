package com.example.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    // ▼▼▼ [実習1] 以下のメソッドを追加 ▼▼▼
    /**
     * IDを降順に並べ替え、最初の1件を取得します。
     * (SQL: SELECT * FROM users ORDER BY id DESC LIMIT 1)
     */
    User findFirstByOrderByIdDesc();
    // ▲▲▲ [実習1] メソッド追加ここまで ▲▲▲
}

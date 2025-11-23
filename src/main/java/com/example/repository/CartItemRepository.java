package com.example.repository;

import java.util.List;   // 追加
import java.util.Optional; // 追加

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.entity.CartItem;
import com.example.entity.Product; // 追加
import com.example.entity.User;    // 追加

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    // ユーザーのカート一覧を取得（登録日時順）
    List<CartItem> findByUserOrderByCreatedAtDesc(User user);

    // (任意) ユーザーと商品でカートアイテムを検索
    Optional<CartItem> findByUserAndProduct(User user, Product product);
}
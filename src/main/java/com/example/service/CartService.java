package com.example.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.entity.CartItem;
import com.example.entity.Product;
import com.example.entity.User;
import com.example.repository.CartItemRepository;
import com.example.repository.ProductRepository;

@Service
public class CartService {

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PurchaseService purchaseService; // 既存の購入サービス

    /**
     * ユーザーのカート情報を取得する
     */
    public List<CartItem> getCartItemsByUser(User user) {
        // CartItemRepositoryは
        // findByUserOrderByCreatedAtDesc(User user)
        // のようなメソッドを持つ必要があります (※CartItemRepository.java)
        return cartItemRepository.findByUserOrderByCreatedAtDesc(user);
    }

    /**
     * カートに商品を追加する
     */
    @Transactional
    public void addToCart(User user, Long productId) throws Exception {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new Exception("商品が存在しません。"));

        // (任意) すでにカートに存在するかチェック
        // Optional<CartItem> existingItem = cartItemRepository.findByUserAndProduct(user, product);
        // if (existingItem.isPresent()) {
        //     // 数量を増やす or 何もしない (今回は単純追加)
        //     throw new Exception("商品は既にカートに追加されています。");
        // }

        CartItem cartItem = new CartItem();
        cartItem.setUser(user);
        cartItem.setProduct(product);
        cartItemRepository.save(cartItem);
    }

    /**
     * カートから商品を削除する
     */
    @Transactional
    public void removeFromCart(Long cartItemId, User user) throws Exception {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new Exception("カートアイテムが存在しません。"));

        // 削除しようとしているアイテムが本当にログインユーザーのものか確認
        if (!cartItem.getUser().equals(user)) {
            throw new Exception("他のユーザーのカートアイテムは削除できません。");
        }

        cartItemRepository.delete(cartItem);
    }

    /**
     * カート内の商品すべてを購入処理する
     */
    @Transactional
    public void purchaseCart(User user) throws Exception {
        List<CartItem> cartItems = getCartItemsByUser(user);
        if (cartItems.isEmpty()) {
            throw new Exception("カートに商品がありません。");
        }

        // 商品IDのリストを作成
        List<Long> productIdsList = cartItems.stream()
                                            .map(item -> item.getProduct().getId())
                                            .collect(Collectors.toList());

        // 既存の購入処理サービスを呼び出す
        purchaseService.processPurchase(user, productIdsList);

        // 購入が完了したらカートを空にする
        cartItemRepository.deleteAll(cartItems);
    }
}

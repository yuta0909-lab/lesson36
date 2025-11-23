package com.example.controller;

import java.util.List; // 追加

import org.springframework.beans.factory.annotation.Autowired; // 追加
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable; // 追加
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam; // 追加
import org.springframework.web.servlet.mvc.support.RedirectAttributes; // 追加

import com.example.entity.CartItem; // 追加
import com.example.entity.User;     // 追加
import com.example.security.CustomUserDetails;
import com.example.service.CartService;     // 追加
import com.example.service.PurchaseService; // 追加 (ユーザー情報取得のため)

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService; // 作成したCartService

    @Autowired
    private PurchaseService purchaseService; // ユーザー情報取得用

    /**
     * カート一覧表示
     */
    @GetMapping
    public String showCart(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        // ログインユーザーの情報を取得
        User user = purchaseService.getUserByEmail(userDetails.getUsername());

        // カートアイテムを取得
        List<CartItem> cartItems = cartService.getCartItemsByUser(user);

        // 合計金額を計算
        int totalPrice = cartItems.stream()
                                .mapToInt(item -> item.getProduct().getPrice())
                                .sum();

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("totalPrice", totalPrice);

        return "cart/cart.html";
    }

    /**
     * カート追加処理
     */
    @PostMapping("/add")
    public String addToCart(@RequestParam Long productId,
                            @AuthenticationPrincipal CustomUserDetails userDetails,
                            RedirectAttributes redirectAttributes) {
        try {
            User user = purchaseService.getUserByEmail(userDetails.getUsername());
            cartService.addToCart(user, productId);
            redirectAttributes.addFlashAttribute("success", "商品をカートに追加しました。");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "カートへの追加に失敗しました: " + e.getMessage());
        }

        // 元の商品詳細ページに戻る
        return "redirect:/products/" + productId;
    }

    /**
     * カート削除処理
     * (注: update/{id} は今回の要件にないため、削除して remove/{id} を実装します)
     */
    @PostMapping("/remove/{id}")
    public String removeFromCart(@PathVariable Long id,
                                 @AuthenticationPrincipal CustomUserDetails userDetails,
                                 RedirectAttributes redirectAttributes) {
        try {
            User user = purchaseService.getUserByEmail(userDetails.getUsername());
            cartService.removeFromCart(id, user);
            redirectAttributes.addFlashAttribute("success", "商品をカートから削除しました。");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "削除に失敗しました: " + e.getMessage());
        }

        // カート一覧ページにリダイレクト
        return "redirect:/cart";
    }

    /**
     * カート購入処理 (新規追加)
     */
    @PostMapping("/purchase")
    public String purchaseCart(@AuthenticationPrincipal CustomUserDetails userDetails,
                             RedirectAttributes redirectAttributes) {
        try {
            User user = purchaseService.getUserByEmail(userDetails.getUsername());
            // カート内の商品すべてを購入するサービスを呼び出す
            cartService.purchaseCart(user);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "購入処理中にエラーが発生しました: " + e.getMessage());
            // エラーの場合はカートページに戻る
            return "redirect:/cart";
        }

        // 成功時は購入完了ページへ
        return "purchase/complete";
    }

    /* * @PostMapping("/update/{id}")
     * public String updateCartItem() {
     * return "";
     * }
     * (↑ 要件になかったため削除しました)
     */
}
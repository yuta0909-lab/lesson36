package com.example.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
// ▼▼▼ [実習3] 以下の3つの import を追加します ▼▼▼
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import com.example.entity.Product;
import com.example.repository.ProductRepository;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    // ▼▼▼ [実習3] TransactionTemplate をインジェクションします ▼▼▼
    @Autowired
    private TransactionTemplate transactionTemplate;
    // ▲▲▲ [実習3] 追加ここまで ▲▲▲


    // すべての商品を取得（変更なし）
    public List<Product> getAllProducts() {
        return productRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    // IDで商品を取得（変更なし）
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    // 商品を保存（作成・更新）（変更なし）
    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    // ▼▼▼ [実習3] deleteProduct メソッドを TransactionTemplate を使うように修正 ▼▼▼
    public void deleteProduct(Long id) {
        // 元のコード：
        // productRepository.deleteById(id);

        // TransactionTemplate を使用したコード：
        transactionTemplate.execute(new TransactionCallback<Void>() {
            @Override
            public Void doInTransaction(TransactionStatus status) {
                // ▼▼▼ この try ブロックが重要です ▼▼▼
                try {
                    // 実際の削除処理
                    productRepository.deleteById(id);

                    // --- ▼▼▼ ロールバックテスト用 ▼▼▼ ---
                    // 課題の動作確認を行う際は、以下の2行のコメントを解除します

                    //System.out.println("★ロールバックテスト実行中。削除されません。");
                    //status.setRollbackOnly(); // この行でトランザクションを強制的にロールバックさせます

                    // --- ▲▲▲ ロールバックテスト用 ▲▲▲ ---

                    return null; // 正常終了

                // ▼▼▼ エラーの原因：この catch ブロックが抜けていました ▼▼▼
                } catch (Exception e) {
                    // もし productRepository.deleteById(id) などで例外が発生した場合

                    // 手動でロールバックを指示します
                    status.setRollbackOnly();

                    // 例外をラップして再スローし、呼び出し元にエラーを伝えます
                    throw new RuntimeException("商品削除処理中にエラーが発生しました", e);
                }
                // ▲▲▲ catch ブロックここまで ▲▲▲
            }
        });
    }
    // ▲▲▲ [実習3] 修正ここまで ▲▲▲
}
package com.example.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.entity.User;
import com.example.service.UserService;

@RestController
@RequestMapping("/java")
public class ReviewController {

    @Autowired
    UserService userService;

    Logger logger = LoggerFactory.getLogger(ReviewController.class);

    @GetMapping("/latest")
    public String getLatestUser() {

        // ▼▼▼ [実習2] try-catch を追加 ▼▼▼
        try {
            // 実習1で作成した処理（変更なし）
            User latestUser = userService.getLatestUser();

            // ユーザーが1人もいない場合、latestUser は null になる
            if (latestUser == null) {
                // 課題の仕様：
                // NullPointerException が発生するのを待つのではなく、
                // null の時点でユーザーが見つからないケースとして処理する
                String errorMessage = "Userが見つかりませんでした。";
                logger.error(errorMessage); // errorレベルでログ出力
                return errorMessage; // 画面に表示
            }

            // ユーザーが見つかった場合（latestUser が null でない場合）
            String latestEmployeeName = latestUser.getName();
            logger.info(latestEmployeeName);
            return latestEmployeeName;

        } catch (Exception e) {
            // もし `if (latestUser == null)` のチェックを忘れるなどして
            // NullPointerException が発生した場合でも、ここでキャッチする
            String errorMessage = "Userが見つかりませんでした。";

            // 課題の指示通り、メッセージのみを error レベルで出力
            logger.error(errorMessage);
            // ※デバッグ時は logger.error(errorMessage, e); としてスタックトレースも出すと良い

            return errorMessage; // 画面に表示
        }
        // ▲▲▲ [実習2] 修正ここまで ▲▲▲
    }
}

package store_management.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// アクセス拒否などのエラー画面を表示するController
@Controller
public class ErrorController {

	// 403エラーが発生した際にアクセスするURL
	@GetMapping("/error/403")
	public String forbidden() {
		// 403エラー専用のThymeleafテンプレートを表示する
		return "error/403";
	}
}

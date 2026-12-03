
package store_management.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// ログイン画面の表示を担当するController
@Controller
public class LoginController {

	// ログイン画面を表示する
	@GetMapping("/login")
	public String showLoginForm() {
		// login.htmlを表示する
		return "login";
	}
}

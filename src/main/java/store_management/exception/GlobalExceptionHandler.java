
package store_management.exception;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.resource.NoResourceFoundException;

// アプリケーション全体で発生する例外をまとめて処理するクラス
@ControllerAdvice
public class GlobalExceptionHandler {

	// エラー情報をログに記録するためのLogger
	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	// リクエストされたURLに応じてリダイレクト先を決定する
	private String getRedirectPath(String requestURI) {

		if (requestURI.startsWith("/sales")) {
			return "redirect:/sales";

		} else if (requestURI.startsWith("/staff")) {
			return "redirect:/staff";

		} else if (requestURI.startsWith("/target")) {
			return "redirect:/sales/monthly-sales";

		} else if (requestURI.startsWith("/users/user-edit/")) {
			return "redirect:" + requestURI;

		} else if (requestURI.startsWith("/users/user-list")) {
			return "redirect:/users/user-list";

		} else if (requestURI.startsWith("/users/user-form")) {
			return "redirect:/users/user-form";
		} else if (requestURI.startsWith("/my/target")) {
			return "redirect:/my/target";

		} else if (requestURI.startsWith("/products")) {
			return "redirect:/products";

		} else {
			return "redirect:/";
		}
	}

	// データが見つからない場合や業務ルールに違反した場合の例外処理
	@ExceptionHandler({
			ResourceNotFoundException.class,
			BusinessRuleException.class
	})
	public String handleException(
			RuntimeException e,
			HttpServletRequest request,
			RedirectAttributes redirectAttributes) {

		// エラーメッセージをリダイレクト先の画面に引き継ぐ
		redirectAttributes.addFlashAttribute("failedMsg", e.getMessage());

		// リクエスト元に応じた画面へ戻す
		return getRedirectPath(request.getRequestURI());
	}

	// アクセス権限がない場合の例外処理
	@ExceptionHandler(AccessDeniedException.class)
	@ResponseStatus(HttpStatus.FORBIDDEN)
	public String handleAccessDenied() {

		// 403エラー画面を表示する
		return "error/403";
	}

	// 静的リソースが見つからない場合の例外処理
	@ExceptionHandler(NoResourceFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public void handleResourceNotFound(NoResourceFoundException e) {

		// 詳細な情報をデバッグログに記録する
		log.debug("静的リソースが見つかりません: {}", e.getResourcePath());
	}

	// 上記以外の予期しない例外を処理する
	@ExceptionHandler(Exception.class)
	public String handleUnexpectedException(
			Exception e,
			HttpServletRequest request,
			RedirectAttributes redirectAttributes) {

		// 例外の詳細情報をエラーログに記録する
		log.error("予期しないエラーが発生しました", e);

		// ユーザーには内部情報を見せず、共通のエラーメッセージを表示する
		redirectAttributes.addFlashAttribute(
				"failedMsg",
				"予期しないエラーが発生しました。時間をおいて再度お試しください");

		// リクエスト元に応じた画面へ戻す
		return getRedirectPath(request.getRequestURI());
	}
}

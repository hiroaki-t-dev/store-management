
package store_management.security;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

// 初回パスワード変更が必要なユーザーのアクセスを制御するフィルター
public class PasswordChangeFilter extends OncePerRequestFilter {

	// リクエストごとに初回パスワード変更の状態を確認する
	@Override
	protected void doFilterInternal(
			HttpServletRequest request,
			HttpServletResponse response,
			FilterChain filterChain)
			throws ServletException, IOException {

		// アプリケーションのContext Pathを除いたリクエスト先を取得する
		String servletPath = request.getServletPath();

		// 現在の認証情報を取得する
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		// ログイン済みで、独自のユーザー情報を持つ場合のみ処理する
		if (authentication != null
				&& authentication.isAuthenticated()
				&& authentication.getPrincipal() instanceof CustomUserDetails userDetails) {

			// 初回パスワード変更が必要な場合、変更画面以外へのアクセスを制限する
			if (userDetails.isMustChangePassword()
					&& !servletPath.equals("/password/change")) {

				// パスワード変更画面へリダイレクトする
				response.sendRedirect(request.getContextPath() + "/password/change");
				return;
			}
		}

		// アクセスを許可して次のフィルターへ処理を渡す
		filterChain.doFilter(request, response);
	}

	// 初回パスワード変更画面と静的ファイルはアクセス制限の対象外にする
	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {

		// Context Pathを除いたリクエスト先を取得する
		String servletPath = request.getServletPath();

		// パスワード変更画面と静的ファイルへのアクセスではフィルター処理を行わない
		return servletPath.equals("/password/change")
				|| servletPath.startsWith("/css/")
				|| servletPath.startsWith("/js/")
				|| servletPath.startsWith("/images/");
	}
}

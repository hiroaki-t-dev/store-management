
package store_management.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import store_management.security.CustomUserDetails;
import store_management.security.CustomUserDetailsService;
import store_management.security.PasswordChangeFilter;

// Spring Securityの認証・認可設定を管理するクラス
@Configuration
// @PreAuthorizeなどのメソッド単位のアクセス制御を有効にする
@EnableMethodSecurity
public class SecurityConfig {

	// ログイン時にユーザー情報を取得するサービス
	private final CustomUserDetailsService customUserDetailsService;

	// 必要な依存関係を受け取るコンストラクタ
	public SecurityConfig(CustomUserDetailsService customUserDetailsService) {
		this.customUserDetailsService = customUserDetailsService;
	}

	// パスワードをBCrypt方式でハッシュ化するためのBean
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	// ユーザー情報の取得とパスワード照合を行う認証プロバイダー
	@Bean
	public DaoAuthenticationProvider daoAuthenticationProvider(
			PasswordEncoder passwordEncoder) {

		DaoAuthenticationProvider provider = new DaoAuthenticationProvider(customUserDetailsService);

		provider.setPasswordEncoder(passwordEncoder);

		return provider;
	}

	// URLごとのアクセス権限や認証フィルターを設定する
	@Bean
	public SecurityFilterChain securityFilterChain(
			HttpSecurity http,
			PasswordChangeFilter passwordChangeFilter,
			DaoAuthenticationProvider daoAuthenticationProvider,
			AuthenticationSuccessHandler authenticationSuccessHandler)
			throws Exception {

		// URLごとのアクセス権限を設定する
		http.authorizeHttpRequests(auth -> auth

				// CSS・JavaScriptはログイン前でもアクセス可能
				.requestMatchers("/css/**", "/js/**").permitAll()

				// ログイン画面と403エラー画面はログイン前でもアクセス可能
				.requestMatchers("/login", "/error/403").permitAll()

				// 管理者ダッシュボードはADMINのみ
				.requestMatchers("/admin", "/admin/**").hasRole("ADMIN")

				// 売上の登録・編集画面はADMINのみ
				.requestMatchers(
						HttpMethod.GET,
						"/sales/add",
						"/sales/edit/**")
				.hasRole("ADMIN")

				// 売上の登録・更新・削除処理はADMINのみ
				.requestMatchers(
						HttpMethod.POST,
						"/sales/add",
						"/sales/update",
						"/sales/delete/**")
				.hasRole("ADMIN")

				// スタッフ・ユーザー・全体目標の管理はADMINのみ
				.requestMatchers(
						"/staff/**",
						"/users/**",
						"/target/**")
				.hasRole("ADMIN")

				// 監査ログの閲覧はADMINのみ
				.requestMatchers("/audit-logs/**").hasRole("ADMIN")

				// 個人向け機能はUSERのみ
				.requestMatchers("/my/**").hasRole("USER")

				// その他の売上関連機能はADMIN・USERがアクセス可能
				.requestMatchers("/sales/**").hasAnyRole("ADMIN", "USER")

				// 上記以外はログイン済みユーザーのみアクセス可能
				.anyRequest().authenticated());

		// アクセス権限がない場合の遷移先を設定する
		http.exceptionHandling(exception -> exception
				.accessDeniedPage("/error/403"));

		// ログイン画面とログイン成功後の処理を設定する
		http.formLogin(form -> form
				.loginPage("/login")
				.successHandler(authenticationSuccessHandler)
				.permitAll());

		// ログアウト成功後はログイン画面へ戻す
		http.logout(logout -> logout
				.logoutSuccessUrl("/login?logout"));

		// 使用する認証プロバイダーを登録する
		http.authenticationProvider(daoAuthenticationProvider);

		// 初回パスワード変更を制御するフィルターを追加する
		http.addFilterAfter(
				passwordChangeFilter,
				UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	// ログイン成功後の遷移先をユーザーの状態と権限に応じて切り替える
	@Bean
	public AuthenticationSuccessHandler authenticationSuccessHandler() {
		return (request, response, authentication) -> {

			// ログインしたユーザーの詳細情報を取得する
			CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

			// 初回パスワード変更が必要な場合は変更画面へ遷移する
			if (userDetails.isMustChangePassword()) {
				response.sendRedirect(
						request.getContextPath() + "/password/change");
				return;
			}

			// 通常ログインの場合は成功メッセージをセッションに保存する
			request.getSession().setAttribute(
					"successMsg", "ログインしました");

			// ADMINの場合は管理者ダッシュボードへ遷移する
			boolean isAdmin = authentication.getAuthorities().stream()
					.anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

			if (isAdmin) {
				response.sendRedirect(request.getContextPath() + "/admin");
				return;
			}

			// USERの場合はユーザーダッシュボードへ遷移する
			boolean isUser = authentication.getAuthorities().stream()
					.anyMatch(authority -> authority.getAuthority().equals("ROLE_USER"));

			if (isUser) {
				response.sendRedirect(request.getContextPath() + "/my");
				return;
			}

			// ADMIN・USER以外の権限の場合は403画面へ遷移する
			response.sendRedirect(request.getContextPath() + "/error/403");
		};
	}

	// 初回パスワード変更を制御するフィルターをBeanとして登録する
	@Bean
	public PasswordChangeFilter passwordChangeFilter() {
		return new PasswordChangeFilter();
	}

	// PasswordChangeFilterのサーブレットフィルターへの二重登録を防ぐ
	@Bean
	public FilterRegistrationBean<PasswordChangeFilter> passwordChangeFilterRegistration(
			PasswordChangeFilter passwordChangeFilter) {

		FilterRegistrationBean<PasswordChangeFilter> registration = new FilterRegistrationBean<>(passwordChangeFilter);

		// Spring Securityのフィルターチェーンだけで実行する
		registration.setEnabled(false);

		return registration;
	}
}

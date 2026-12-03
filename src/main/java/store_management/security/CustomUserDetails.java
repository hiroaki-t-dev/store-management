package store_management.security;

import java.util.Collection;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import store_management.entity.User;

// アプリ独自のUser情報をSpring Securityで利用できる形式にするクラス
public class CustomUserDetails implements UserDetails {

	// 認証対象となるユーザー情報
	private final User user;

	// Userエンティティを受け取り、認証用ユーザー情報として保持する
	public CustomUserDetails(User user) {
		this.user = user;
	}

	// ユーザーに付与されている権限を取得する
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole()));
	}

	// ログインに使用するユーザー名を取得する
	@Override
	public String getUsername() {
		return user.getUsername();
	}

	// ハッシュ化されたパスワードを取得する
	@Override
	public @Nullable String getPassword() {
		return user.getPasswordHash();
	}

	// ログインユーザーに紐付いているスタッフIDを取得する
	public Long getStaffId() {
		return user.getStaffId();
	}

	// ログインユーザー自身のIDを取得する
	public Long getUserId() {
		return user.getId();
	}

	// 初回ログイン時などにパスワード変更が必要か取得する
	public boolean isMustChangePassword() {
		return user.isMustChangePassword();
	}
}
package store_management.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import store_management.entity.User;
import store_management.repository.UserRepository;

// Spring Securityからの認証要求を受け取り、ユーザー情報を取得するサービス
@Service
public class CustomUserDetailsService implements UserDetailsService {

	// ユーザー情報を取得するRepository
	private final UserRepository userRepository;

	// UserRepositoryを受け取るコンストラクタ
	public CustomUserDetailsService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	// ログイン時に入力されたユーザー名からユーザー情報を取得する
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

		// ユーザー名に一致するユーザーを検索する
		// 該当するユーザーが存在しない場合は認証用の例外を発生させる
		User user = userRepository.findByUsername(username)
				.orElseThrow(() -> new UsernameNotFoundException("ユーザーが見つかりません"));

		// 取得したユーザー情報をSpring Security用の形式に変換して返す
		return new CustomUserDetails(user);
	}
}
package store_management.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import store_management.entity.User;
import store_management.repository.UserRepository;

// アプリ起動時に初期管理者アカウントを作成するクラス
@Component
public class DataInitializer implements CommandLineRunner {

	// ユーザー情報を操作するRepository
	private final UserRepository userRepository;

	// パスワードをハッシュ化するPasswordEncoder
	private final PasswordEncoder passwordEncoder;

	// 初期管理者のユーザー名を設定ファイルから取得
	@Value("${initial.admin.username}")
	private String initialAdminUsername;

	// 初期管理者の表示名を設定ファイルから取得
	@Value("${initial.admin.name}")
	private String initialAdminName;

	// 初期管理者のパスワードを設定ファイルから取得
	@Value("${initial.admin.password}")
	private String initialAdminPassword;

	// 必要な依存関係を受け取るコンストラクタ
	public DataInitializer(
			UserRepository userRepository,
			PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	// アプリ起動時に初期管理者アカウントの存在を確認する
	@Override
	public void run(String... args) {

		// ADMIN権限を持つユーザーが存在するか確認
		boolean exists = userRepository.existsByRole("ADMIN");

		// ADMINが存在しない場合のみ初期管理者を作成
		if (!exists) {

			User user = new User();

			// 初期管理者のユーザー名を設定
			user.setUsername(initialAdminUsername);

			// 初期管理者の表示名を設定
			user.setName(initialAdminName);

			// パスワードをハッシュ化して保存
			user.setPasswordHash(
					passwordEncoder.encode(initialAdminPassword));

			// 管理者権限を設定
			user.setRole("ADMIN");

			// ADMINにはスタッフ情報を紐付けない
			user.setStaffId(null);

			// 初回パスワード変更を不要に設定
			user.setMustChangePassword(false);

			// 初期管理者アカウントをデータベースに保存
			userRepository.save(user);
		}
	}
}
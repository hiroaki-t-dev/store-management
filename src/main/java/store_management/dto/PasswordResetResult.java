
package store_management.dto;

// パスワード再発行の結果を保持するDTO
public class PasswordResetResult {

	// 対象ユーザーのログインID
	private final String username;

	// 再発行した初期パスワード
	private final String initialPassword;

	// ログインIDと初期パスワードを受け取るコンストラクタ
	public PasswordResetResult(String username, String initialPassword) {
		this.username = username;
		this.initialPassword = initialPassword;
	}

	// ログインIDを取得する
	public String getUsername() {
		return username;
	}

	// 初期パスワードを取得する
	public String getInitialPassword() {
		return initialPassword;
	}
}


package store_management.dto;

import lombok.Getter;
import lombok.Setter;

// ユーザー登録結果を受け取るDTO
@Getter
@Setter
public class UserRegistrationResult {

	// 登録したログインID
	private String username;

	// 生成された初期パスワード
	private String initialPassword;

	// ログインIDと初期パスワードを設定する
	public UserRegistrationResult(String username, String initialPassword) {
		this.username = username;
		this.initialPassword = initialPassword;
	}

}

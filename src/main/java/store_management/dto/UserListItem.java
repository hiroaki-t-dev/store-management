
package store_management.dto;

import java.time.LocalDateTime;

// ユーザー一覧画面に表示する情報を取得するDTO
public interface UserListItem {

	// ユーザーID
	Long getUserId();

	// ログインID
	String getUsername();

	// ユーザー名
	String getName();

	// 権限区分
	String getRole();

	// 紐付けられたスタッフ名
	String getStaffName();

	// 登録日時
	LocalDateTime getCreatedAt();
}

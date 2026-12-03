package store_management.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

// ユーザー情報を管理するEntity
@Entity
@Getter
@Setter
@Table(name = "users")
public class User {

	// ユーザーID（主キー・自動採番）
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// ログイン時に使用するID（重複不可）
	@Column(nullable = false, length = 50, unique = true)
	private String username;

	// ユーザーの表示名
	@Column(nullable = false, length = 100)
	private String name;

	// ハッシュ化されたパスワード
	@Column(name = "password_hash", nullable = false, length = 255)
	private String passwordHash;

	// ユーザー区分（ADMIN / USER）
	@Column(nullable = false, length = 20)
	private String role;

	// USERに紐付けるスタッフID
	@Column(name = "staff_id")
	private Long staffId;

	// 初回ログイン時にパスワード変更を要求するかどうか
	@Column(name = "must_change_password", nullable = false)
	private boolean mustChangePassword = true;

	// 登録日時・更新日時はデータベース側で自動管理する
	@Column(name = "created_at", nullable = false, insertable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
	private LocalDateTime updatedAt;
}
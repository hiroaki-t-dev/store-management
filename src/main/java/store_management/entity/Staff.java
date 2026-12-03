package store_management.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import lombok.Getter;
import lombok.Setter;

// 従業員情報を管理するEntity
@Entity
@Getter
@Setter
public class Staff {

	// 主キー：従業員ID（データベースで自動採番）
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// 従業員名（必須・最大100文字）
	@Column(nullable = false, length = 100)
	private String name;

	// 入社日（必須）
	@Column(name = "hire_date", nullable = false)
	private LocalDate hireDate;

	// 在籍状況（例：在籍、退職）
	@Column(nullable = false)
	private String status;
}
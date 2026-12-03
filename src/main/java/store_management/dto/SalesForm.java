package store_management.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import org.springframework.format.annotation.DateTimeFormat;

import lombok.Getter;
import lombok.Setter;

// 売上登録・更新画面の入力値を保持するDTO
@Getter
@Setter
public class SalesForm {

	// 更新時に使用する売上ID
	private Long id;

	// 売上を担当するスタッフのID
	@NotNull(message = "担当スタッフを選択してください")
	private Long staffId;

	// 売上が発生した日時
	@DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
	@NotNull(message = "売上日時を入力してください")
	private LocalDateTime saleDate;

	// 売上に含まれる商品情報のリスト
	@Valid
	private List<SalesItemForm> items = new ArrayList<>(
			List.of(new SalesItemForm()));
}
package store_management.service;

import java.time.LocalDate;
import java.time.YearMonth;

import org.springframework.stereotype.Service;

import store_management.dto.SalesTargetForm;
import store_management.entity.SalesTarget;
import store_management.exception.BusinessRuleException;
import store_management.exception.ResourceNotFoundException;
import store_management.repository.SalesTargetRepository;

// 売上目標に関する業務処理を担当するService
@Service
public class SalesTargetService {

	// 売上目標データのDB操作を行うRepository
	private final SalesTargetRepository salesTargetRepository;

	// Repositoryを受け取って初期化する
	public SalesTargetService(SalesTargetRepository salesTargetRepository) {
		this.salesTargetRepository = salesTargetRepository;
	}

	// 売上目標を新規登録する
	public void registerSalesTarget(SalesTargetForm salesTargetForm) {

		// YearMonthを月初の日付に変換する
		LocalDate date = salesTargetForm.getTargetMonth().atDay(1);

		// 同じ月の売上目標が既に登録されていないか確認する
		if (salesTargetRepository.findByTargetMonth(date).isPresent()) {
			throw new BusinessRuleException("この月の目標は既に登録されています");
		}

		// 登録する売上目標Entityを作成する
		SalesTarget salesTarget = new SalesTarget();

		salesTarget.setTargetMonth(date);
		salesTarget.setTargetAmount(salesTargetForm.getTargetAmount());

		// 売上目標をDBに保存する
		salesTargetRepository.save(salesTarget);
	}

	// 登録済みの売上目標を更新する
	public void updateSalesTarget(SalesTargetForm salesTargetForm) {

		// 対象月を月初の日付に変換する
		LocalDate targetMonth = salesTargetForm.getTargetMonth().atDay(1);

		// 対象月の売上目標を取得する（存在しない場合は例外を発生させる）
		SalesTarget salesTarget = salesTargetRepository
				.findByTargetMonth(targetMonth)
				.orElseThrow(() -> new ResourceNotFoundException("指定された月は存在しません"));

		// 売上目標金額を更新する
		salesTarget.setTargetAmount(salesTargetForm.getTargetAmount());

		// 更新した売上目標をDBに保存する
		salesTargetRepository.save(salesTarget);
	}

	// 指定した月の売上目標を取得する
	public SalesTarget getSalesTarget(YearMonth targetMonth) {

		// 対象月を月初の日付に変換する
		LocalDate date = targetMonth.atDay(1);

		// 売上目標を検索し、存在しない場合は例外を発生させる
		return salesTargetRepository.findByTargetMonth(date)
				.orElseThrow(() -> new ResourceNotFoundException("指定された月は存在しません"));
	}

	// 指定した月の売上目標をフォーム用DTOに変換する
	public SalesTargetForm getSalesTargetForm(YearMonth targetMonth) {

		// 対象月の売上目標を取得する
		SalesTarget salesTarget = getSalesTarget(targetMonth);

		// フォーム用DTOを作成する
		SalesTargetForm form = new SalesTargetForm();

		// Entityの値をフォーム用DTOに設定する
		form.setTargetMonth(YearMonth.from(salesTarget.getTargetMonth()));
		form.setTargetAmount(salesTarget.getTargetAmount());

		return form;
	}

	// 指定した月の売上目標を削除する
	public void deleteSalesTarget(YearMonth targetMonth) {

		// 対象月の売上目標を取得する
		SalesTarget salesTarget = getSalesTarget(targetMonth);

		// DBから売上目標を削除する
		salesTargetRepository.delete(salesTarget);
	}

}
package com.collaboportal.spnohin.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import com.collaboportal.common.error.InternalErrorCode;
import com.collaboportal.common.exception.CommonException;
import com.collaboportal.spnohin.model.CommonUpdateCaseRequestParameter;
import com.collaboportal.spnohin.repository.CommonUpdateCaseMapper;

@Service
public class CommonUpdateCaseServiceImpl implements CommonUpdateCaseService {

	/** 症例情報新規登録・更新共通マッパー */
	private final CommonUpdateCaseMapper commonUpdateCaseMapper;

	/** コンストラクタ */
	public CommonUpdateCaseServiceImpl(CommonUpdateCaseMapper commonUpdateCaseMapper) {
		this.commonUpdateCaseMapper = commonUpdateCaseMapper;
	}

	/**
	 * 入力された内容のチェックをする
	 * 
	 * @param param パラメータ
	 */
	@Override
	public void checkInput(CommonUpdateCaseRequestParameter param) {

		// 投与(処方)回数チェック
		checkToyoCount(param);

		// 次回投与(処方)予定日チェック
		checkNextToyoYmd(param);
	}

	/**
	 * 投与(処方)回数チェック
	 * 
	 * @param param パラメータ
	 */
	private void checkToyoCount(CommonUpdateCaseRequestParameter param) {
		// 投与(処方)回数不明フラグが0（不明なし）の場合のみチェック
		if ("0".equals(param.getToyo_cnt_flg())) {
			int checkToyoCountResult = commonUpdateCaseMapper.checkToyoCnt(param.getKnjjh_id(), param.getKkk_id(),
					param.getToyo_cnt());

			if (checkToyoCountResult == 1) {
				throw new CommonException(InternalErrorCode.TOYO_COUNT_INVALID_ERROR);
			}
		}
	}

	/**
	 * 次回投与(処方)予定日チェック
	 * 
	 * @param param パラメータ
	 */
	private void checkNextToyoYmd(CommonUpdateCaseRequestParameter param) {
		// 処方日不明フラグが0（不明なし）かつ次回投与予定日不明フラグが0（不明なし）の場合
		if ("0".equals(param.getShoho_ymd_flg()) && "0".equals(param.getNext_toyo_ymd_flg())) {

			// 次回投与予定日が処方日より以前でないかチェック
			if (param.getShoho_ymd() != null && param.getNext_toyo_ymd() != null) {
				// 日付文字列をLocalDateに変換して比較
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
				LocalDate shohoDate = LocalDate.parse(param.getShoho_ymd(), formatter);
				LocalDate nextToyoDate = LocalDate.parse(param.getNext_toyo_ymd(), formatter);

				// 次回投与予定日が処方日より前の場合はエラー
				if (nextToyoDate.isBefore(shohoDate)) {
					throw new CommonException(InternalErrorCode.NEXT_TOYO_YMD_INVALID_ERROR);
				}
			}
		}
	}

	/**
	 * 不明区分の設定
	 * 
	 * @param param パラメータ
	 */
	@Override
	public void setFumeiKbn(CommonUpdateCaseRequestParameter param) {
		int fumei_kbn = 0;
		// 投与日不明フラグが1の場合、不明区分に1を加える
		if ("1".equals(param.getToyo_ymd_flg())) {
			fumei_kbn += 1;
		}
		// 処方日不明フラグが1の場合、不明区分に2を加える。
		if ("1".equals(param.getShoho_ymd_flg())) {
			fumei_kbn += 2;
		}
		// 投与(処方)回数不明フラグが1の場合、不明区分に4を加える
		if ("1".equals(param.getToyo_cnt_flg())) {
			fumei_kbn += 4;
		}
		// 次回投与(処方)予定日不明フラグが1の場合、不明区分に8を加える
		if ("1".equals(param.getNext_toyo_ymd_flg())) {
			fumei_kbn += 8;
		}
		param.setFumei_kbn(fumei_kbn);
	}

	/**
	 * SP品販売実績更新
	 * 
	 * @param param パラメータ
	 */
	@Override
	public void updateSales(CommonUpdateCaseRequestParameter param) {
		// SP品販売実績を更新
		int updateCount = commonUpdateCaseMapper.updateSales(
				param.getUser_id(),
				param.getNohinkahi_joho_id());

		// 更新件数が0件の場合、エラーを返す
		if (updateCount == 0) {
			throw new CommonException(InternalErrorCode.SYSTEM_ERROR);
		}
	}
}

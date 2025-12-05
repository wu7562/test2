package com.collaboportal.spnohin.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.collaboportal.spnohin.service.SearchShoreKanriStatusListService;
import com.collaboportal.spnohin.entity.SearchShoreKanriStatusList;
import com.collaboportal.spnohin.entity.SearchShoreKanriStatusListResult;
import com.collaboportal.spnohin.model.CsvShoreKanriStatusListRequestParameter;
import com.collaboportal.spnohin.model.SearchShoreKanriStatusListRequestParameter;

import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import javax.validation.Valid;
import com.collaboportal.common.jwt.utils.JwtClaimUtils;
import com.collaboportal.common.utils.WebContextUtil;

import java.io.BufferedWriter;
import java.io.OutputStreamWriter;
import java.nio.charset.Charset;

@RestController
@RequestMapping("/api")
public class CsvShoreKanriStatusListController {

	/** 状況一覧検索サービス */
	private final SearchShoreKanriStatusListService service;

	/** コンストラクタ */
	public CsvShoreKanriStatusListController(SearchShoreKanriStatusListService service) {
		this.service = service;
	}

	/** CSVヘッダー行 - 本部権限 */
	private static final String CSV_HEADER_HONBU = "\"患者ID\""
			+ ",\"患者イニシャル\",\"性別\",\"体重\",\"生年月日\",\"医療機関名\",\"医療機関DCFコード\",\"院内識別番号\","
			+ "\"検査名①\",\"検査名①有無\",\"検査名②\",\"検査名②有無\",\"接種済みワクチン\",\"接種済みワクチン有無\",\"治療歴\",\"治療歴有無\","
			+ "\"投与(処方)開始予定日\",\"投与(処方)数\",\"投与(処方)量\",\"備考1\",\"備考2\",\"備考3\",\"備考4\",\"備考5\""
			+ ",\"納品先得意先コード\",\"得意先施設名\",\"JANコード\",\"製品名\",\"規格/容量\",\"注文数\","
			+ "\"伝票No.\",\"伝票行\",\"売上計上年月日\",\"販売数\","
			+ "\"患者ID入力ステータス\",\"症例入力ステータス\",\"納品可否入力ステータス\",\"納品予定日(希望納期)\","
			+ "\"投与(処方)予定日\",\"処方元医療機関DCFコード\",\"処方元医療機関\",\"診療科名\","
			+ "\"医師名\",\"エンドユーザー施設名\",\"可否判断における補足\",\"投与(処方)回数\","
			+ "\"処方日\",\"処方日不明\",\"処方日数\",\"投与日\","
			+ "\"投与日不明\",\"投与(処方)量\",\"次回投与(処方)予定日\",\"次回処方予定日不明\","
			+ "\"MRへの連絡\",\"症例入力者\",\"患者ID削除日\",\"納品可否依頼削除日\","
			+ "\"備考1\",\"備考2\",\"備考3\",\"備考4\",\"備考5\","
			+ "\"備考1\",\"備考2\",\"備考3\",\"備考4\",\"備考5\"";

	/** CSVヘッダー行 - 一般権限 */
	private static final String CSV_HEADER_SHITEN = "\"患者ID\""
			+ ",\"納品先得意先コード\",\"得意先施設名\",\"JANコード\",\"製品名\",\"規格/容量\",\"注文数\","
			+ "\"伝票No.\",\"伝票行\",\"売上計上年月日\",\"販売数\","
			+ "\"患者ID入力ステータス\",\"症例入力ステータス\",\"納品可否入力ステータス\",\"納品予定日(希望納期)\","
			+ "\"投与(処方)予定日\",\"処方元医療機関DCFコード\",\"処方元医療機関\",\"診療科名\","
			+ "\"医師名\",\"エンドユーザー施設名\",\"可否判断における補足\",\"投与(処方)回数\","
			+ "\"処方日\",\"処方日不明\",\"処方日数\",\"投与日\","
			+ "\"投与日不明\",\"投与(処方)量\",\"次回投与(処方)予定日\",\"次回処方予定日不明\","
			+ "\"MRへの連絡\",\"症例入力者\",\"納品可否依頼削除日\","
			+ "\"備考1\",\"備考2\",\"備考3\",\"備考4\",\"備考5\","
			+ "\"備考1\",\"備考2\",\"備考3\",\"備考4\",\"備考5\"";

	/** 改行コード */
	private final String LF = "\r\n";

	/** カンマ */
	private final String COMMA = ",";

	/** ダブルクォーテーション */
	private final String DOUBLEQUOTATION = "\"";

	/** 文字コード設定 */
	private static final Charset CHARSET = StandardCharsets.UTF_8;

	/**
	 * 状況一覧検索(CSV出力)
	 * 
	 * @param param 状況一覧検索(CSV出力)パラメータ
	 */
	@GetMapping("/shoreKanriStatusList_csv")
	public ResponseEntity<StreamingResponseBody> csvShoreKanriStatusList(
			@Valid CsvShoreKanriStatusListRequestParameter csvParam) {

		// JWTからロールを取得する
		String authtoken = WebContextUtil.getCookieValue("AuthToken");
		int role = JwtClaimUtils.getRoleAsInt(authtoken).orElse(0);

		// ロールのビット値を利用して「本部ユーザー」かどうかを判定
		csvParam.setHead_quarters_Flag((role & 1) == 1 ? 1 : 0);
		final int head_quarters_Flag = csvParam.getHead_quarters_Flag();

		// SearchShoreKanriStatusListRequestParameterへ自動コピー
		final SearchShoreKanriStatusListRequestParameter param = new SearchShoreKanriStatusListRequestParameter();
		BeanUtils.copyProperties(csvParam, param);

		// サービスを呼び出す
		final SearchShoreKanriStatusListResult result = getSearchResult(param);

		// 検索結果が0件の場合は404エラーを返す
		if (result == null || result.getStatus_list() == null || result.getStatus_list().isEmpty()) {
			return ResponseEntity.notFound().build();
		}

		// CSVヘッダーを動的に生成
		final String csvHeader = head_quarters_Flag == 1 ? CSV_HEADER_HONBU : CSV_HEADER_SHITEN;

		// CSVストリーム生成
		StreamingResponseBody stream = outputStream -> {
			try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(outputStream, CHARSET))) {
				// ヘッダー行
				bw.write(csvHeader);
				bw.write(LF);

				// データ行
				if (result != null && result.getStatus_list() != null) {
					for (var shore : result.getStatus_list()) {
						bw.write(buildCsvLine(shore, head_quarters_Flag));
						bw.write(LF);
					}
				}
				bw.flush();
			}
		};

		// ファイル名に日付を追加
		LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Tokyo"));
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
		String formattedDateTime = now.format(formatter);
		String fileNamePrefix = head_quarters_Flag == 1 ? "Sales_performance_inquiry_honbu_"
				: "Sales_performance_inquiry_shiten_";
		String fileName = fileNamePrefix + formattedDateTime + ".csv";

		// レスポンスヘッダー設定
		return ResponseEntity.ok()
				.contentType(new MediaType("text", "csv", CHARSET))
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
				.header(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "Content-Disposition") // ← Axiosでヘッダー参照可能にする
				.body(stream);
	}

	private SearchShoreKanriStatusListResult getSearchResult(SearchShoreKanriStatusListRequestParameter param) {
		return service.searchShoreKanriStatusList(param);
	}

	/**
	 * データ行書き出し
	 */
	private String buildCsvLine(SearchShoreKanriStatusList shore, int head_quarters_Flag) {
		StringBuilder line = new StringBuilder();

		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getKnjjh_id()))).append(DOUBLEQUOTATION).append(COMMA);

		if (head_quarters_Flag == 1) {
			line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getKnjjh_initial()))).append(DOUBLEQUOTATION)
					.append(COMMA);
			line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getKnjjh_sex()))).append(DOUBLEQUOTATION)
					.append(COMMA);
			line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getKnjjh_weight()))).append(DOUBLEQUOTATION)
					.append(COMMA);
			line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getKnjjh_birthday()))).append(DOUBLEQUOTATION)
					.append(COMMA);
			line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getKnjjh_iryokikan_mei()))).append(DOUBLEQUOTATION)
					.append(COMMA);
			line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getKnjjh_iryokikan_dcf())))
					.append(DOUBLEQUOTATION)
					.append(COMMA);
			line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getPt_id_for_hco()))).append(DOUBLEQUOTATION)
					.append(COMMA);
			line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getKensa_1_mei()))).append(DOUBLEQUOTATION)
					.append(COMMA);
			line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getKensa_1_umu()))).append(DOUBLEQUOTATION)
					.append(COMMA);
			line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getKensa_2_mei()))).append(DOUBLEQUOTATION)
					.append(COMMA);
			line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getKensa_2_umu()))).append(DOUBLEQUOTATION)
					.append(COMMA);
			line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getSesshuzumi_wakuchin_mei())))
					.append(DOUBLEQUOTATION)
					.append(COMMA);
			line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getSesshuzumi_wakuchin_umu())))
					.append(DOUBLEQUOTATION)
					.append(COMMA);
			line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getChiryoreki_mei()))).append(DOUBLEQUOTATION)
					.append(COMMA);
			line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getChiryoreki_umu()))).append(DOUBLEQUOTATION)
					.append(COMMA);
			line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getToyo_shoho_start_ymd())))
					.append(DOUBLEQUOTATION)
					.append(COMMA);
			line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getToyo_shoho_su()))).append(DOUBLEQUOTATION)
					.append(COMMA);
			line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getToyo_shoho_ryo()))).append(DOUBLEQUOTATION)
					.append(COMMA);
			line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getBiko_1_knjjh()))).append(DOUBLEQUOTATION)
					.append(COMMA);
			line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getBiko_2_knjjh()))).append(DOUBLEQUOTATION)
					.append(COMMA);
			line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getBiko_3_knjjh()))).append(DOUBLEQUOTATION)
					.append(COMMA);
			line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getBiko_4_knjjh()))).append(DOUBLEQUOTATION)
					.append(COMMA);
			line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getBiko_5_knjjh()))).append(DOUBLEQUOTATION)
					.append(COMMA);
		}

		line.append(DOUBLEQUOTATION).append(escapeCsv(formatTokCod(nvl(shore.getTok_cod()))))
				.append(DOUBLEQUOTATION).append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getTok_ryk_mei_kj()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getJan_cod()))).append(DOUBLEQUOTATION).append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getSeihin_mei()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getKikaku_yoryo()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getToyo_vial_count()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		String dpyNo = nvl(shore.getDpy_no());
		String dpyBno = nvl(shore.getDpy_bno());
		String dpyKnoGb = nvl(shore.getDpy_kno_gb());
		String dpyFull = "";
		if (!dpyNo.isEmpty() || !dpyBno.isEmpty() || !dpyKnoGb.isEmpty()) {
			dpyFull = dpyNo + "-" + dpyBno + "-" + dpyKnoGb;
		}
		line.append(DOUBLEQUOTATION).append(escapeCsv(dpyFull)).append(DOUBLEQUOTATION).append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getDpy_lno()))).append(DOUBLEQUOTATION).append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getUriage_ymd()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getUriage_num()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getKnjjh_id_nyuryoku_status()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getSpnohin_his_status()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getNohin_kahi_nyuryoku_status())))
				.append(DOUBLEQUOTATION).append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getKibo_nohin_ymd()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getToyo_yotei_ymd()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getShoho_moto_dcf_cod()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getShoho_moto_iryokikan_mei()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getShinryoka_mei()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getIshi_mei()))).append(DOUBLEQUOTATION).append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getEndoyuza_shisetsu_mei()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getKahi_handan_kekka_hosoku()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getShoho_cnt()))).append(DOUBLEQUOTATION).append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getShoho_ymd()))).append(DOUBLEQUOTATION).append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getShoho_ymd_fumei()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getShoho_days()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getToyo_ymd()))).append(DOUBLEQUOTATION).append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getToyo_ymd_fumei()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getToyo_amt()))).append(DOUBLEQUOTATION).append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getNext_toyo_ymd()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getNext_toyo_ymd_fumei()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getMr_rnrk_zku()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getHis_nyuryoku_sya()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		if (head_quarters_Flag == 1) {
			line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getKnjjh_dlt_ymd()))).append(DOUBLEQUOTATION)
					.append(COMMA);
		}
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getNohinkahi_joho_dlt_ymd()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getBiko_1_nohin()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getBiko_2_nohin()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getBiko_3_nohin()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getBiko_4_nohin()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getBiko_5_nohin()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getBiko_1_his()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getBiko_2_his()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getBiko_3_his()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getBiko_4_his()))).append(DOUBLEQUOTATION)
				.append(COMMA);
		line.append(DOUBLEQUOTATION).append(escapeCsv(nvl(shore.getBiko_5_his()))).append(DOUBLEQUOTATION)
				.append(COMMA);

		return line.toString();
	}

	// nullを空文字に置換
	private String nvl(Object v) {
		return v == null ? "" : v.toString();
	}

	// CSV内の " を "" に置換
	private String escapeCsv(String s) {
		return s.replace("\"", "\"\"");
	}

	// 得意先コードをフォーマット
	private String formatTokCod(String tokCod) {
		if (tokCod == null || tokCod.length() <= 4) {
			return tokCod;
		}
		return tokCod.substring(0, 4) + "-" + tokCod.substring(4);
	}

}

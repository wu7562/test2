package com.collaboportal.spnohin.service;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Primary;
import com.collaboportal.common.exception.CommonException;
import com.collaboportal.common.error.InternalErrorCode;
import com.collaboportal.spnohin.entity.DcfSearchResult;
import com.collaboportal.spnohin.model.DcfSearchRequestParameter;
import com.collaboportal.spnohin.repository.DcfSearchMapper;

import org.springframework.util.StringUtils;

@Primary
@Service
public class DcfSearchServiceImpl implements DcfSearchService {

	/** 変換対象ハイフン 正規表現 */
	private final String hyphenRegex = "[-ー‐‑–—―−ｰ]";

	/** 半角ハイフン */
	private final String hyphen = "-";

	/** 半角カナ変換対応マップ（要素はコード最下部） */
	private static final Map<String, String> HALF_KANA_MAP;

	/** DCF検索 マッパー */
	private final DcfSearchMapper dcfSearchMapper;

	/** コンストラクタ */
	public DcfSearchServiceImpl(DcfSearchMapper dcfSearchMapper) {
		this.dcfSearchMapper = dcfSearchMapper;
	}

	/**
	 * DCF検索
	 * 
	 * @param param DCF検索パラメータ
	 * 
	 * @return DcfSearchResult マッピング用レスポンスボディ
	 */
	@Override
	public DcfSearchResult getDcfSearchList(DcfSearchRequestParameter param) {

		// 処方元医療機関名の入力がある場合、処方元医療機関名の変換をおこなう
		if (StringUtils.hasText(param.getPre_nm())) {

			// %や_のエスケープ処理
			String escape_pre_nm = escapeStr(param.getPre_nm());

			// 半角カナに変換する
			String conv_pre_nm = convertHalfKana(escape_pre_nm);

			// 変換後の値を含めたパラメータに再設定
			param = new DcfSearchRequestParameter(
					escape_pre_nm, conv_pre_nm,
					param.getPre_prf_cod(), param.getPre_adr(),
					param.getPre_tel_no(), param.getLimit(), param.getOffset());
		}

		// クエリ実行
		DcfSearchResult dcfSearch = dcfSearchMapper.getDcfSearch(param);

		// クエリの取得件数が0件の場合、取得件数0件の例外を投げる
		if (dcfSearch == null || dcfSearch.getLst_pre_inf() == null || dcfSearch.getLst_pre_inf().isEmpty()) {
			throw new CommonException(InternalErrorCode.RECORD_NOT_FOUND_ERROR);
		}

		return dcfSearch;

	}

	/**
	 * エスケープ処理メソッド
	 * 
	 * @param input 入力文字
	 * 
	 * @return 変換後文字列
	 */
	private String escapeStr(String input) {
		return input.replaceAll("%", "\\\\%").replaceAll("_", "\\\\_");
	}

	/**
	 * 半角カナ変換メソッド
	 * 
	 * @param input 変換対象文字列
	 * 
	 * @return 変換後文字列
	 */
	private String convertHalfKana(String input) {

		// 返却用
		String returnStr = input;

		// すべてのハイフンを、半角「-」(ハイフン)に変換する
		returnStr = returnStr.replaceAll(hyphenRegex, hyphen);

		// 全角カナ、全角かな、 拗音および促音をすべて半角カナ(大文字)に変換する
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < returnStr.length(); i++) {
			if (HALF_KANA_MAP.containsKey(String.valueOf(returnStr.charAt(i)))) {
				sb.append(HALF_KANA_MAP.get(String.valueOf(returnStr.charAt(i))));
			} else {
				sb.append(String.valueOf(returnStr.charAt(i)));
			}
		}
		returnStr = sb.toString();

		return returnStr;
	}

	/** 半角カナ変換対応マップ 初期化生成 */
	static {
		HashMap<String, String> map = new HashMap<String, String>();
		map.put("ア", "ｱ");
		map.put("イ", "ｲ");
		map.put("ウ", "ｳ");
		map.put("エ", "ｴ");
		map.put("オ", "ｵ");
		map.put("カ", "ｶ");
		map.put("キ", "ｷ");
		map.put("ク", "ｸ");
		map.put("ケ", "ｹ");
		map.put("コ", "ｺ");
		map.put("ガ", "ｶﾞ");
		map.put("ギ", "ｷﾞ");
		map.put("グ", "ｸﾞ");
		map.put("ゲ", "ｹﾞ");
		map.put("ゴ", "ｺﾞ");
		map.put("サ", "ｻ");
		map.put("シ", "ｼ");
		map.put("ス", "ｽ");
		map.put("セ", "ｾ");
		map.put("ソ", "ｿ");
		map.put("ザ", "ｻﾞ");
		map.put("ジ", "ｼﾞ");
		map.put("ズ", "ｽﾞ");
		map.put("ゼ", "ｾﾞ");
		map.put("ゾ", "ｿﾞ");
		map.put("タ", "ﾀ");
		map.put("チ", "ﾁ");
		map.put("ツ", "ﾂ");
		map.put("テ", "ﾃ");
		map.put("ト", "ﾄ");
		map.put("ダ", "ﾀﾞ");
		map.put("ヂ", "ﾁﾞ");
		map.put("ヅ", "ﾂﾞ");
		map.put("デ", "ﾃﾞ");
		map.put("ド", "ﾄﾞ");
		map.put("ナ", "ﾅ");
		map.put("ニ", "ﾆ");
		map.put("ヌ", "ﾇ");
		map.put("ネ", "ﾈ");
		map.put("ノ", "ﾉ");
		map.put("ハ", "ﾊ");
		map.put("ヒ", "ﾋ");
		map.put("フ", "ﾌ");
		map.put("ヘ", "ﾍ");
		map.put("ホ", "ﾎ");
		map.put("バ", "ﾊﾞ");
		map.put("ビ", "ﾋﾞ");
		map.put("ブ", "ﾌﾞ");
		map.put("ベ", "ﾍﾞ");
		map.put("ボ", "ﾎﾞ");
		map.put("パ", "ﾊﾟ");
		map.put("ピ", "ﾋﾟ");
		map.put("プ", "ﾌﾟ");
		map.put("ペ", "ﾍﾟ");
		map.put("ポ", "ﾎﾟ");
		map.put("マ", "ﾏ");
		map.put("ミ", "ﾐ");
		map.put("ム", "ﾑ");
		map.put("メ", "ﾒ");
		map.put("モ", "ﾓ");
		map.put("ヤ", "ﾔ");
		map.put("ユ", "ﾕ");
		map.put("ヨ", "ﾖ");
		map.put("ラ", "ﾗ");
		map.put("リ", "ﾘ");
		map.put("ル", "ﾙ");
		map.put("レ", "ﾚ");
		map.put("ロ", "ﾛ");
		map.put("ワ", "ﾜ");
		map.put("ヲ", "ｦ");
		map.put("ン", "ﾝ");

		map.put("ァ", "ｱ");
		map.put("ィ", "ｲ");
		map.put("ゥ", "ｳ");
		map.put("ェ", "ｴ");
		map.put("ォ", "ｵ");

		map.put("ッ", "ﾂ");
		map.put("ャ", "ﾔ");
		map.put("ュ", "ﾕ");
		map.put("ョ", "ﾖ");

		map.put("ｧ", "ｱ");
		map.put("ｨ", "ｲ");
		map.put("ｩ", "ｳ");
		map.put("ｪ", "ｴ");
		map.put("ｫ", "ｵ");

		map.put("ｯ", "ﾂ");
		map.put("ｬ", "ﾔ");
		map.put("ｭ", "ﾕ");
		map.put("ｮ", "ﾖ");

		map.put("あ", "ｱ");
		map.put("い", "ｲ");
		map.put("う", "ｳ");
		map.put("え", "ｴ");
		map.put("お", "ｵ");
		map.put("か", "ｶ");
		map.put("き", "ｷ");
		map.put("く", "ｸ");
		map.put("け", "ｹ");
		map.put("こ", "ｺ");
		map.put("が", "ｶﾞ");
		map.put("ぎ", "ｷﾞ");
		map.put("ぐ", "ｸﾞ");
		map.put("げ", "ｹﾞ");
		map.put("ご", "ｺﾞ");
		map.put("さ", "ｻ");
		map.put("し", "ｼ");
		map.put("す", "ｽ");
		map.put("せ", "ｾ");
		map.put("そ", "ｿ");
		map.put("ざ", "ｻﾞ");
		map.put("じ", "ｼﾞ");
		map.put("ず", "ｽﾞ");
		map.put("ぜ", "ｾﾞ");
		map.put("ぞ", "ｿﾞ");
		map.put("た", "ﾀ");
		map.put("ち", "ﾁ");
		map.put("つ", "ﾂ");
		map.put("て", "ﾃ");
		map.put("と", "ﾄ");
		map.put("だ", "ﾀﾞ");
		map.put("ぢ", "ﾁﾞ");
		map.put("づ", "ﾂﾞ");
		map.put("で", "ﾃﾞ");
		map.put("ど", "ﾄﾞ");
		map.put("な", "ﾅ");
		map.put("に", "ﾆ");
		map.put("ぬ", "ﾇ");
		map.put("ね", "ﾈ");
		map.put("の", "ﾉ");
		map.put("は", "ﾊ");
		map.put("ひ", "ﾋ");
		map.put("ふ", "ﾌ");
		map.put("へ", "ﾍ");
		map.put("ほ", "ﾎ");
		map.put("ば", "ﾊﾞ");
		map.put("び", "ﾋﾞ");
		map.put("ぶ", "ﾌﾞ");
		map.put("べ", "ﾍﾞ");
		map.put("ぼ", "ﾎﾞ");
		map.put("ぱ", "ﾊﾟ");
		map.put("ぴ", "ﾋﾟ");
		map.put("ぷ", "ﾌﾟ");
		map.put("ぺ", "ﾍﾟ");
		map.put("ぽ", "ﾎﾟ");
		map.put("ま", "ﾏ");
		map.put("み", "ﾐ");
		map.put("む", "ﾑ");
		map.put("め", "ﾒ");
		map.put("も", "ﾓ");
		map.put("や", "ﾔ");
		map.put("ゆ", "ﾕ");
		map.put("よ", "ﾖ");
		map.put("ら", "ﾗ");
		map.put("り", "ﾘ");
		map.put("る", "ﾙ");
		map.put("れ", "ﾚ");
		map.put("ろ", "ﾛ");
		map.put("わ", "ﾜ");
		map.put("を", "ｦ");
		map.put("ん", "ﾝ");

		map.put("ぁ", "ｱ");
		map.put("ぃ", "ｲ");
		map.put("ぅ", "ｳ");
		map.put("ぇ", "ｴ");
		map.put("ぉ", "ｵ");

		map.put("っ", "ﾂ");
		map.put("ゃ", "ﾔ");
		map.put("ゅ", "ﾕ");
		map.put("ょ", "ﾖ");
		HALF_KANA_MAP = Collections.unmodifiableMap(map);
	}
}

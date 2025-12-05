import { ResponseBase } from './http'

/**
 * 納品可否初期表示 API リクエスト
 * @property nohinkahi_joho_id 納品可否判断情報内部ID
 */
export type GetRequest = {
  nohinkahi_joho_id: string
}

/**
 * 納品可否初期表示 API レスポンス
 * @property kikaku_id  企画ID
 * @property kikaku_mei  企画名
 * @property knjjh_id  患者ID
 * @property nouhin_kahi_cd  納品可否判断結果コード
 * @property nouhin_kahi  納品可否判断結果
 * @property shoho_moto_iryokikan_name  処方元医療機関名
 * @property shoho_moto_dcf_cod  処方元医療機関DCFコード
 * @property shinryoka_mei  診療科名
 * @property ishi_mei  医師名
 * @property nb_syhcd_new  内部商品コード
 * @property jan_cod  JANコード
 * @property seihin_mei  製品名
 * @property kikaku_yoryo  規格/容量
 * @property toyo_vial_count  注文数
 * @property juhachu_ymd  受発注日
 * @property kibo_shoho_yotei_ymd  納品予定日(希望納期)
 * @property toyo_yotei_ymd  投与(処方)予定日
 * @property iraisakiheno_renraku  依頼先への連絡
 * @property tok_cod  納品先得意先コード
 * @property tok_ryk_mei_kj  納品先施設名
 * @property shiten_tanto_mei  スズケン支店名・担当者名
 * @property tok_tel_no  電話番号
 * @property tok_fax_no  FAX番号
 * @property endoyuza_shisetsu_mei  エンドユーザー施設名
 * @property nohin_kahi_handan_kekka_hosoku  可否判断における補足
 * @property biko1  備考1
 * @property biko2  備考2
 * @property biko3  備考3
 * @property biko4  備考4
 * @property biko5  備考5
 * @property knjjh_id_knjjh  患者ID（患者情報）
 * @property shoho_moto_iryokikan_name_knjjh  処方元医療機関名（患者情報）
 * @property shoho_moto_dcf_cod_knjjh  処方元医療機関DCFコード（患者情報）
 * @property shinryoka_mei_knjjh  診療科名（患者情報）
 * @property ishi_mei_knjjh  医師名（患者情報）
 */
export type GetResponse = {
  /** 企画ID */
  kikaku_id: string
  /** 企画名 */
  kikaku_mei: string
  /** 患者ID */
  knjjh_id: string
  /** 納品可否判断結果コード */
  nouhin_kahi_cd: string
  /** 納品可否判断結果 */
  nouhin_kahi: string
  /** 処方元医療機関名 */
  shoho_moto_iryokikan_name: string
  /** 処方元医療機関DCFコード */
  shoho_moto_dcf_cod: string
  /** 診療科名 */
  shinryoka_mei: string
  /** 医師名 */
  ishi_mei: string
  /** 内部商品コード */
  nb_syhcd_new: string
  /** JANコード */
  jan_cod: string
  /** 製品名 */
  seihin_mei: string
  /** 規格/容量 */
  kikaku_yoryo: string
  /** 注文数 */
  toyo_vial_count: string
  /** 受発注日 */
  juhachu_ymd: string
  /** 納品予定日(希望納期) */
  kibo_shoho_yotei_ymd: string
  /** 投与(処方)予定日 */
  toyo_yotei_ymd: string
  /** 依頼先への連絡 */
  iraisakiheno_renraku: string
  /** 納品先得意先コード */
  tok_cod: string
  /** 得意先施設名 */
  tok_ryk_mei_kj: string
  /** スズケン支店・担当者名 */
  shiten_tanto_mei: string
  /** 電話番号 */
  tok_tel_no: string
  /** FAX番号 */
  tok_fax_no: string
  /** エンドユーザー施設名 */
  endoyuza_shisetsu_mei: string
  /** 可否判断における補足 */
  nohin_kahi_handan_kekka_hosoku: string
  /** 備考1 */
  biko1: string
  /** 備考2 */
  biko2: string
  /** 備考3 */
  biko3: string
  /** 備考4 */
  biko4: string
  /** 備考5 */
  biko5: string
  /** 患者ID（患者情報） */
  knjjh_id_knjjh: string
  /** 処方元医療機関名（患者情報） */
  shoho_moto_iryokikan_name_knjjh: string
  /** 処方元医療機関DCFコード（患者情報） */
  shoho_moto_dcf_cod_knjjh: string
  /** 診療科名（患者情報） */
  shinryoka_mei_knjjh: string
  /** 医師名（患者情報） */
  ishi_mei_knjjh: string
} & ResponseBase

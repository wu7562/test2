import { ResponseBase } from './http'

/**
 * 納品可否依頼入力 API リクエスト
 * @property kikaku_id  企画ID
 * @property knjjh_id  患者ID
 * @property shoho_moto_iryokikan_mei  処方元医療機関名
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
 * @property tok_cod  納品先得意先コード
 * @property shiten_tanto_mei  スズケン支店・担当者名
 * @property tok_tel_no  電話番号
 * @property tok_fax_no  FAX番号
 * @property endoyuza_shisetsu_mei  エンドユーザー施設名
 * @property nohin_kahi_handan_kekka_hosoku  可否判断における補足
 * @property biko1  備考1
 * @property biko2  備考2
 * @property biko3  備考3
 * @property biko4  備考4
 * @property biko5  備考5
 * @property shokai_or_nikaime_kbn  初回or2回目区分
 */
export type PostRequest = {
  kikaku_id: string
  knjjh_id: string
  shoho_moto_iryokikan_mei: string
  shoho_moto_dcf_cod: string
  shinryoka_mei: string
  ishi_mei: string
  nb_syhcd_new: string
  jan_cod: string
  seihin_mei: string
  kikaku_yoryo: string
  toyo_vial_count: string
  juhachu_ymd: string
  kibo_shoho_yotei_ymd: string
  toyo_yotei_ymd: string
  tok_cod: string
  shiten_tanto_mei: string
  tok_tel_no: string
  tok_fax_no: string
  endoyuza_shisetsu_mei: string
  nohin_kahi_handan_kekka_hosoku: string
  biko1: string
  biko2: string
  biko3: string
  biko4: string
  biko5: string
  shokai_or_nikaime_kbn: string
}

/**
 * 納品可否依頼入力 API レスポンス
 */
export type PostResponse = ResponseBase

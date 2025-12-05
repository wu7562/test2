import { ResponseBase } from './http'

/**
 * 患者ID一覧CSV出力 API リクエスト
 * @property kanj_id 患者ID
 * @property gender 性別
 * @property birth 生年月日
 * @property medicine_cd 薬剤コード
 * @property reg_date_st 登録開始日
 * @property reg_date_ed 登録終了日
 */

export type GetRequest = {
    /** 患者ID */
    kanj_id: string
    /** 性別 */
    gender: string
    /** 生年月日 */
    birth: string
    /** 薬剤コード */
    medicine_cd: string
    /** 登録開始日 */
    reg_date_st: string
    /** 登録終了日 */
    reg_date_ed: string
}

/**
 * 患者ID一覧画面検索 API レスポンス
 * @property knj_inf 処方元情報（csv文字列）
 */

export type GetResponse = {
    /** 患者ID情報（csv文字列） */
    knj_inf: string
} & ResponseBase

import { ResponseBase } from './http'

/**症例情報新規登録　API リクエスト
 * @property nohinkahi_joho_id	納品可否判断情報内部ID
 * @property knjjh_id 患者ID
 * @property kkk_id 企画ID
 * @property toyo_ymd 投与日
 * @property toyo_ymd_flg 投与日不明フラグ
 * @property shoho_ymd 処方日
 * @property shoho_ymd_flg 処方日不明フラグ
 * @property toyo_cnt 投与(処方)回数
 * @property toyo_cnt_flg 投与(処方)回数不明フラグ
 * @property toyo_amt 投与(処方)量
 * @property shoho_days 処方日数
 * @property next_toyo_ymd 次回投与(処方)予定日
 * @property next_toyo_ymd_flg 次回投与(処方)予定日不明
 * @property mr_rnrk_zku MRへの連絡
 * @property biko_1 備考1
 * @property biko_2 備考2
 * @property biko_3 備考3
 * @property biko_4 備考4
 * @property biko_5 備考5
 */
export type PostRequest ={
    nohinkahi_joho_id:string
    knjjh_id :string
    kkk_id :string
    toyo_ymd :string
    toyo_ymd_flg :string
    shoho_ymd :string
    shoho_ymd_flg :string
    toyo_cnt :string
    toyo_cnt_flg :string
    toyo_amt :string
    shoho_days :string
    next_toyo_ymd :string
    next_toyo_ymd_flg :string
    mr_rnrk_zku :string
    biko_1 :string
    biko_2 :string
    biko_3 :string
    biko_4 :string
    biko_5 :string
}

/**
 * 症例情報新規登録 API レスポンス
 */
export type PostResponse  =ResponseBase
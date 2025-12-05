import { ResponseBase } from './http'

/**
 * 納品可否判断入力 API リクエスト
 * @property nohinkahi_joho_id  納品可否判断情報内部ID
 * @property nohin_kahi_handan_kekka  納品可否判断結果
 * @property iraisakiheno_renraku  依頼先への連絡
 */
export type PostRequest = {
  nohinkahi_joho_id: string
  nohin_kahi_handan_kekka: string
  iraisakiheno_renraku: string
}

/**
 * 納品可否判断入力 API レスポンス
 */
export type PostResponse = ResponseBase

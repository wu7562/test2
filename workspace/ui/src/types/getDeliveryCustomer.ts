import { ResponseBase } from './http'

/**
 * 納品先得意先取得 API リクエスト
 * @property tok_cod 納品先得意先コード
 */
export type GetRequest = {
  /** 納品先得意先コード */
  tok_cod: string
}

/**
 * 納品先得意先取得 API レスポンス
 * @property tok_ryk_mei_kj 納品先施設名
 */
export type GetResponse = {
  /** 納品先施設名 */
  tok_ryk_mei_kj: string
} & ResponseBase
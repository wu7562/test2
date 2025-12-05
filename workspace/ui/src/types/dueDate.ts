import { ResponseBase } from "./http"

/**
 * 予定日取得 API リクエスト
 * @property tok_cod - 得意先コード
 */
export type GetRequest = {
    tok_cod: string,
}

/**
 * 予定日取得 API レスポンス
 * @property due_dt - 予定日
 */
export type GetResponse = {
    due_dt: string
} & ResponseBase;

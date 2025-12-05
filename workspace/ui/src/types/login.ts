import { ResponseBase } from "./http"

/**
 * ログイン API リクエスト
 * @property id - ID
 * @property pwd - パスワード
 */
export type PostRequest = {
    id:String,
    pwd:String
}

/**
 * ログイン API レスポンス
 * @property next_url - 次画面へのURL
 * @property ircode - 復帰コード
 * @property detail - 詳細コード
 */
export type PostResponse = {
    next_url: string;
    ircode: number;
    detail: number;
} & ResponseBase

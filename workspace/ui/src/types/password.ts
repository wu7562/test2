import { ResponseBase } from "./http";

/**
 * パスワード変更 API リクエスト
 * @property id - ID
 * @property pst_pwd - 元パスワード
 * @property new_pwd - 新パスワード
 */
export type PostRequest = {
  id: string;
  pst_pwd: string;
  new_pwd: string;
};

/**
 * パスワード変更 API レスポンス
 * @property ircode - 復帰コード
 * @property detail - 詳細コード
 */
export type PostResponse = {
  ircode: number;
  detail: number;
} & ResponseBase;

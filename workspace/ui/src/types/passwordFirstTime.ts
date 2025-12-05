import { ResponseBase } from './http'
import { reactive } from 'vue'

/**
 * パスワード設定 API リクエスト
 * @property id - ID
 * @property pre_pwd - 初期パスワード
 * @property new_pwd - 入力初回パスワード
 */
export type PostRequest = {
  id: string
  pre_pwd: string
  new_pwd: string
}

/**
 * パスワード設定 API レスポンス
 * @property ircode - 復帰コード
 * @property detail - 詳細コード
 */
export type PostResponse = {
  ircode: number
  detail: number
} & ResponseBase

//画面遷移時　値受け渡し
export const setParams: params = reactive({
  id: '',
  password: '',
})

/**
 * 画面遷移時　値受け渡し
 * @property id - ログインID
 * @property password - 初回パスワード
 */
export type params = {
  id: string
  password: string
}

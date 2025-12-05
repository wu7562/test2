import { PostRequest, PostResponse } from '@/types/passwordFirstTime'
import { Http } from '@/api/interface/http'
import { getValue, setAuth, setClbId, setId, setShnkbn } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 初回パスワード設定 API スタブ
 */
export class PasswordFirstTimeStub implements Http<PostRequest, PostResponse> {
  get(url: string, param: PostRequest): Promise<PostResponse> {
    throw new Error('Method not implemented.')
  }

  /**
   * POSTリクエスト呼び出し
   * @param url URLの末尾
   * @param param パラメータ
   * @returns APIレスポンス
   */
  async post(url: string, param: PostRequest): Promise<PostResponse> {
    //1000ミリ秒待つ
    await wait(1000)

    // レスポンス定義
    const response: PostResponse = {
      nb_err_cod: '200',
      err_msg: '',
      err_level: '',
      ircode: 0,
      detail: 0,
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('password_first_stub')
    // 正常終了
    if (!stub || stub == '1') {
      setId(param.id)
      setShnkbn('1')
      setAuth('test2')
      setClbId('clb2')
    }
    // DBの更新失敗
    else if (stub === '11') {
      response.ircode = 8
      response.detail = 1
    }
    // 認証失敗
    else if (stub === '12') {
      response.ircode = 8
      response.detail = 2
    }
    // タイムアウト
    else if (stub === '21') {
      response.nb_err_cod = '-1'
    }
    // ネットワークエラー
    else if (stub === '22') {
      response.nb_err_cod = '-3'
    }

    return response
  }

  /**
   * 初回パスワード設定
   * @param param パラメータ
   */
  async put(url: string, param: PostRequest): Promise<PostResponse> {
    throw new Error('Method not implemented.')
  }

  /**
   * HTTP Request by delete
   * @param url URLの末尾
   * @param param パラメータ
   */
  delete(url: string, param: PostRequest): Promise<PostResponse> {
    throw new Error('Method not implemented.')
  }
}

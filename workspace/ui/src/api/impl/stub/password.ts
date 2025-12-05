import { PostRequest, PostResponse } from '@/types/password'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * パスワード API スタブ
 */
export class PasswordStub implements Http<PostRequest, PostResponse> {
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
    const stub = getValue('password_stub')
    // 正常終了
    if (!stub || stub === '1') {
    }
    // 認証エラー
    else if (stub === '11') {
      response.ircode = 8
      response.detail = 1
    }
    // 新パスワード登録失敗
    else if (stub === '12') {
      response.ircode = 8
      response.detail = 5
    }
    // 内部エラーを参照
    else if (stub === '13') {
      response.ircode = 12
      response.detail = 1
      response.err_msg = '不明なエラー発生'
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

  async put(url: string, param: PostRequest): Promise<PostResponse> {
    throw new Error('Method not implemented.')
  }

  delete(url: string, param: PostRequest): Promise<PostResponse> {
    throw new Error('Method not implemented.')
  }
}

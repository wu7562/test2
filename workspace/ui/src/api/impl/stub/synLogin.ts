import { PostRequest, PostResponse } from '@/types/login'
import { Http } from '@/api/interface/http'
import { getValue, setShnkbn, setAuth, setClbId } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * ログイン-社員 API スタブ
 */
export class SynLoginStub implements Http<PostRequest, PostResponse> {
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
      next_url: '',
      ircode: 0,
      detail: 0,
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('syn_login_stub')

    // 社員 得意先検索画面（Cookieがある場合は履歴一覧画面）遷移
    if (stub === '' || stub === '1') {
      setShnkbn('1')
      setAuth('test2')
      setClbId('clb2')
      response.ircode = 0
      response.detail = 3
    }
    // パスワード不一致
    else if (stub === '11') {
      response.ircode = 8
      response.detail = 1
    }
    // SSO連携リトライ回数が上限数を超えている場合
    else if (stub === '12') {
      response.ircode = 8
      response.detail = 6
    }
    // 上記以外(SSO連携失敗)
    else if (stub === '13') {
      response.ircode = 8
      response.detail = 2
      response.next_url = 'https://www.google.com/'
    }
    // パラメータエラー
    else if (stub === '21') {
      response.nb_err_cod = '400'
    }
    // 業務エラー
    else if (stub === '22') {
      response.nb_err_cod = '404'
    }
    // システムエラー
    else if (stub === '23') {
      response.nb_err_cod = '500'
    }
    // タイムアウト
    else if (stub === '31') {
      response.nb_err_cod = '-1'
    }
    // ネットワークエラー
    else if (stub === '32') {
      response.nb_err_cod = '-3'
    }

    return response
  }

  put(url: string, param: PostRequest): Promise<PostResponse> {
    throw new Error('Method not implemented.')
  }

  delete(url: string, param: PostRequest): Promise<PostResponse> {
    throw new Error('Method not implemented.')
  }
}

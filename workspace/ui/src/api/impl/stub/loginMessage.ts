import { GetRequest, GetResponse, msg_inf } from '@/types/loginMessage'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'
/**
 * ログインメッセージ API
 */
export class LoginMessageStub implements Http<GetRequest, GetResponse> {
  /**
   * GETリクエスト呼び出し
   * @param url URLの末尾
   * @param param パラメータ
   * @returns APIレスポンス
   */
  async get(url: string, param: GetRequest): Promise<GetResponse> {
    //1000ミリ秒待つ
    await wait(1000)

    // レスポンス定義
    const response: GetResponse = {
      nb_err_cod: '200',
      msg_inf: [],
      err_msg: '',
      err_level: '',
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('login_message_stub')
    // 複数件
    if (!stub || stub === '1') {
      const list: msg_inf[] = [
        {
          msg_niy: 'テスト内容1',
        },
        {
          msg_niy: 'テスト内容2',
        },
      ]
      response.msg_inf = list
    }
    // 0件
    else if (stub === '2') {
      response.nb_err_cod = '404'
    }
    // パラメータエラー
    else if (stub === '11') {
      response.nb_err_cod = '400'
    }
    // システムエラー
    else if (stub === '12') {
      response.nb_err_cod = '500'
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

  post(url: string, param: GetRequest): Promise<GetResponse> {
    throw new Error('Method not implemented.')
  }

  put(url: string, param: GetRequest): Promise<GetResponse> {
    throw new Error('Method not implemented.')
  }

  delete(url: string, param: GetRequest): Promise<GetResponse> {
    throw new Error('Method not implemented.')
  }
}

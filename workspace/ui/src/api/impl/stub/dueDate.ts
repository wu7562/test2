import { GetRequest, GetResponse } from '@/types/dueDate'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 予定日取得取得 API スタブ
 */
export class DueDateStub implements Http<GetRequest, GetResponse> {
  /**
   * 予定日取得取得
   * @param url URLの末尾
   * @param param パラメータ
   */
  async get(url: string, param: GetRequest): Promise<GetResponse> {
    //1000ミリ秒待つ
    await wait(1000)

    /**
     * エラーレスポンスFG Cookieにkey値errFgで設定
     * 1:データが存在しない場合
     * 2:システムエラー
     * 3:ネットワークエラー
     * 4:タイムアウトエラー
     * 5:認証不足エラー
     * 6:メンテンナス
     * 未設定:正常
     */
    // 正規表現でcookie値を取得
    const errFg = getValue('dueDtFg')

    let response: GetResponse
    response = {
      nb_err_cod: '200',
      err_msg: '',
      err_level: '',
      due_dt: '20230730',
    }

    // データが存在しない
    if (errFg == '1') {
      response.nb_err_cod = '500'
    }

    // 金曜19時を過ぎた場合
    if (errFg == '2') {
      response.due_dt = ''
    }

    // ネットワークエラー
    if (errFg == '3') {
      response.nb_err_cod = '-3'
    }

    // タイムアウトエラー
    if (errFg == '4') {
      response.nb_err_cod = '-1'
    }

    // 認証不足エラー
    if (errFg == '5') {
      response.nb_err_cod = '401'
    }

    // メンテンナス時
    if (errFg == '6') {
      response.nb_err_cod = '503'
    }

    // Cookie予定日設定用
    if (errFg.length === 8) {
      response.due_dt = errFg
    }

    return Promise.resolve(response)
  }

  async post(url: string, param: GetRequest): Promise<GetResponse> {
    throw new Error('Method not implemented.')
  }

  put(url: string, param: GetRequest): Promise<GetResponse> {
    throw new Error('Method not implemented.')
  }

  delete(url: string, param: GetRequest): Promise<GetResponse> {
    throw new Error('Method not implemented.')
  }
}

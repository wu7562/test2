import { GetRequest, GetResponse, Lst_tok_inf } from '@/types/customer'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'
import * as Paths from '@/router/paths'

//得意先一覧 サンプル
const dataSampleHattyu: Lst_tok_inf = {
  tok_cod: "0001000",
  tok_nm: "テスト得意先名",
  prop_data_flg: "0"
}

/**
 * 得意先一覧取得 API スタブ
 */
export class GetCustomerStub implements Http<GetRequest, GetResponse> {
  /**
  * 得意先一覧取得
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
     * 5:アプリアップデート
     * 未設定:正常
     */
    // 正規表現でcookie値を取得
    const errFg = getValue('customerFg')

    let itemList: Array<Lst_tok_inf> = []

    for (let i = 0; i < 5; i++) {

      let lst_tok_inf: Lst_tok_inf = {
        tok_cod: "000100" + i,
        tok_nm: "テスト得意先名" + i,
        prop_data_flg: i > 2 ? "0" : String(i)
      }

      itemList.push(lst_tok_inf)

    }


    let response: GetResponse
    response = {
      nb_err_cod: '200',
      err_msg: '',
      err_level: '',
      lst_tok_inf: itemList
    }

    // データが存在しない
    if (errFg == '1') {
      response.nb_err_cod = '404'
    }

    // 更新エラー
    if (errFg == '2') {
      response.nb_err_cod = '500'
    }

    // ネットワークエラー
    if (errFg == '3') {
      response.nb_err_cod = '-3'
    }

    // タイムアウトエラー
    if (errFg == '4') {
      response.nb_err_cod = '-1'
    }

    // アプリアップデート
    if (errFg == '5') {
      response.nb_err_cod = '302'
      response.err_msg = '/#' + Paths.ERROR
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

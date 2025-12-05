import { Http } from '@/api/interface/http'
import { GetRequest, GetResponse } from '@/types/getCompany'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 会社リスト取得 API スタブ
 */
export class GetCompanyStub implements Http<GetRequest, GetResponse> {
  /**
   * 会社リスト取得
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
      lst_ksh_inf: [],
      err_msg: '',
      err_level: '',
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('company_stub')
    // 複数件
    if (!stub || stub == '1') {
      const cnt = 5
      // 名称短め
      for (let index = 0; index < cnt; index++) {
        response.lst_ksh_inf.push({
          ksh_no: (index + 1).toString(),
          ksh_nm: '株式会社テスト' + (index + 1),
        })
      }
      // 名称長め
      for (let index = 0; index < cnt; index++) {
        response.lst_ksh_inf.push({
          ksh_no: (index + cnt + 1).toString(),
          ksh_nm: '株式会社テストテストテストテストテスト' + (index + 1),
        })
      }
    }
    // 0件
    else if (stub == '2') {
      response.nb_err_cod = '404'
    }
    // システムエラー
    else if (stub == '3') {
      response.nb_err_cod = '500'
    }
    //リクエストエラー
    else if(stub == '4'){
      response.nb_err_cod='400'
    }
    // タイムアウト
    else if (stub == '11') {
      response.nb_err_cod = '-1'
    }
    // ネットワークエラー
    else if (stub == '12') {
      response.nb_err_cod = '-3'
    }

    return response
  }

  /**
   * HTTP Request by post
   * @param url URLの末尾
   * @param param パラメータ
   */
  post(url: string, param: GetRequest): Promise<GetResponse> {
    throw new Error('Method not implemented.')
  }

  /**
   * HTTP Request by post
   * @param url URLの末尾
   * @param param パラメータ
   */
  put(url: string, param: GetRequest): Promise<GetResponse> {
    throw new Error('Method not implemented.')
  }

  /**
   * HTTP Request by delete
   * @param url URLの末尾
   * @param param パラメータ
   */
  delete(url: string, param: GetRequest): Promise<GetResponse> {
    throw new Error('Method not implemented.')
  }
}

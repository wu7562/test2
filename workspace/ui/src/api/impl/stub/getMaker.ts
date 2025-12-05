import { GetRequest, GetResponse } from '@/types/getMaker'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * メーカー名リスト取得 API スタブ
 */
export class GetMakerStub implements Http<GetRequest, GetResponse> {
  /**
   * メーカー名リスト取得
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
      lst_maker_inf: [],
      err_msg: '',
      err_level: '',
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('maker_stub')
    // 複数件
    if (!stub || stub == '1') {
      response.lst_maker_inf = [
        {
          mak_id: '000001',
          mak_nm: 'メーカーA',
        },
        {
          mak_id: '000002',
          mak_nm: 'メーカーB',
        },
        {
          mak_id: '000003',
          mak_nm: 'メーカーC',
        },
      ]
    }
    // 0件
    else if (stub == '2') {
      response.nb_err_cod = '404'
    }
    // システムエラー
    else if (stub == '3') {
      response.nb_err_cod = '500'
    }
    // タイムアウト
    else if (stub == '11') {
      response.nb_err_cod = '-1'
    }
    // ネットワークエラー
    else if (stub == '12') {
      response.nb_err_cod = '-3'
    }
    else{
            response.lst_maker_inf = [
        {
          mak_id: '000001',
          mak_nm: 'メーカーA',
        },
        {
          mak_id: '000002',
          mak_nm: 'メーカーB',
        },
        {
          mak_id: '000003',
          mak_nm: 'メーカーC',
        },
      ]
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
   * HTTP Request by put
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

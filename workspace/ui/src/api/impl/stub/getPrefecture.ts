import { GetRequest, GetResponse } from '@/types/getPrefecture'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 県リスト取得 API スタブ
 */
export class GetPrefectureStub implements Http<GetRequest, GetResponse> {
  /**
   * 県リスト取得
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
      err_msg: '',
      err_level: '',
      prf_inf: [],
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('getPrefecture_stub')
    // 未入力モード
    if (stub === '1') {
      response.prf_inf = [
        {
          prf_cod: '00',
          prf_nm: '東京',
        },
        {
          prf_cod: '01',
          prf_nm: '大阪',
        },
        {
          prf_cod: '02',
          prf_nm: '愛知',
        },
        {
          prf_cod: '03',
          prf_nm: '宮城',
        },
        {
          prf_cod: '04',
          prf_nm: '福岡',
        },
      ]
    }
    // 0件
    else if (stub === '4') {
      response.nb_err_cod = '404'
    }
    //システムエラー
    else if (stub == '5') {
      response.nb_err_cod = '500'
    }
    // タイムアウト
    else if (stub === '11') {
      response.nb_err_cod = '-1'
    }
    // ネットワークエラー
    else if (stub === '12') {
      response.nb_err_cod = '-3'
    } else {
      response.prf_inf = [
        {
          prf_cod: '00',
          prf_nm: '東京',
        },
        {
          prf_cod: '01',
          prf_nm: '千葉',
        },
        {
          prf_cod: '02',
          prf_nm: '神奈川',
        },
        {
          prf_cod: '03',
          prf_nm: '埼玉',
        },
      ]
    }

    return response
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

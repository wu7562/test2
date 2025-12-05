import { GetRequest, GetResponse } from '@/types/getDrug'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 薬剤名・規格/容量取得 API スタブ
 */
export class GetDrugStub implements Http<GetRequest, GetResponse> {
  /**
   * 薬剤名・規格/容量取得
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
      lst_yaku_inf: [],
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('get_drug_stub')
    // 複数件
    if (!stub || stub == '1') {
      response.lst_yaku_inf = [
        {
          syh_nm: 'メジコン',
          syh_cap: '15mg/500錠',
          naibu_syh_cod: '1037456010101',
          jan_cod: '4987087007039',
        },
        {
          syh_nm: 'パブロンS錠',
          syh_cap: '75錠',
          naibu_syh_cod: '4987306046498',
          jan_cod: '4987306046498',
        },
        {
          syh_nm: 'レスタミンコーワ錠',
          syh_cap: '10mg/500錠',
          naibu_syh_cod: '1037456010101',
          jan_cod: '4987770556707',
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
    else
    {
      response.lst_yaku_inf = [
        {
          syh_nm: 'メジコン',
          syh_cap: '15mg/500錠',
          naibu_syh_cod: '1037456010101',
          jan_cod: '4987087007039',
        },
        {
          syh_nm: 'パブロンS錠',
          syh_cap: '75錠',
          naibu_syh_cod: '4987306046498',
          jan_cod: '4987306046498',
        },
        {
          syh_nm: 'レスタミンコーワ錠',
          syh_cap: '10mg/500錠',
          naibu_syh_cod: '1037456010101',
          jan_cod: '4987770556707',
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

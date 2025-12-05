import { GetRequest, GetResponse } from '@/types/getPatientIdSearchChange'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 納品可否明細(納品可否依頼入力)前回納品表示 API スタブ
 */
export class GetPatientIdSearchChangeStub implements Http<GetRequest, GetResponse> {
  /**
   * 納品可否明細(納品可否依頼入力)前回納品表示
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
      kanja_id: '',
      status: '',
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('getPatientIdSearchChange_stub')
    if (!!!stub || stub === '1') {
      if (param.kanja_id === "111111") {
        response.kanja_id = ""
        response.status = "初回"
      }else {
        response.kanja_id = param.kanja_id
        response.status = "2回目以降"
      }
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

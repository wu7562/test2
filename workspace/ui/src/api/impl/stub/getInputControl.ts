import { GetRequest, GetResponse } from '@/types/getInputControl'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'
import {DeliveryRequestKomokuId,ShoreInputKomokuId,PatientIdInputKomokuId} from '@/util/constant'


/**
 * 入力可否制御取得 API スタブ
 */
export class GetInputControlStub implements Http<GetRequest, GetResponse> {
  /**
   * 入力可否制御取得
   * @param url URLの末尾
   * @param param パラメータ
   * @returns APIレスポンス
   */
  async get(url: string, param: GetRequest): Promise<GetResponse> {
    //1000ミリ秒待つ
    await wait(1000)
    console.log('【スタブが受信したリクエストパラメータ】', JSON.stringify(param, null, 2))

    // レスポンス定義
    const response: GetResponse = {
      nb_err_cod: '200',
      err_msg: '',
      err_level: '',
      inputControlList: [],
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('getInputControl_stub')
    if (!!!stub || stub === '1') {
      // 画面ID：DSN102(納品可否依頼入力)かつ企画ID：111111の場合
      if (param.gamenId === 'DSN102' && param.kikakuId === '111111') {
        for (const komokuId of Object.values(DeliveryRequestKomokuId)) {
          const dsn102Inf = {
            komokuId: komokuId,
            inputEnabled: true,
          }
          response.inputControlList.push(dsn102Inf)
        }
      }
      // 画面ID：DSN102(納品可否依頼入力)かつ企画ID：222222の場合
      if (param.gamenId === 'DSN102' && param.kikakuId === '222222') {
        for (const komokuId of Object.values(DeliveryRequestKomokuId)) {
          const dsn102Inf = {
            komokuId: komokuId,
            inputEnabled: false,
          }
          response.inputControlList.push(dsn102Inf)
        }
      }
      // 画面ID：DSN211(症例入力)かつ企画ID：111111の場合
      if (param.gamenId === 'DSN211' && param.kikakuId === '111111') {
        for (const komokuId of Object.values(ShoreInputKomokuId)) {
          const dsn211Inf = {
            komokuId: komokuId,
            inputEnabled: true,
          }
          response.inputControlList.push(dsn211Inf)
        }
      }
      // 画面ID：DSN211(症例入力)かつ企画ID：222222の場合
      if (param.gamenId === 'DSN211' && param.kikakuId === '222222') {
        for (const komokuId of Object.values(ShoreInputKomokuId)) {
          const dsn211Inf = {
            komokuId: komokuId,
            inputEnabled: false,
          }
          response.inputControlList.push(dsn211Inf)
        }
      }
      // 画面ID：DSN002(患者ID情報新規登録)かつ企画ID：321313213の場合
      if (param.gamenId === 'DSN002' && param.kikakuId === '321313213') {
        for (const komokuId of Object.values(PatientIdInputKomokuId)) {
          const dsn002Inf = {
            komokuId: komokuId,
            inputEnabled: true,
          }
          response.inputControlList.push(dsn002Inf)
        }
      }
      //  画面ID：DSN002(患者ID情報新規登録)かつ企画ID：213131の場合
      if (param.gamenId === 'DSN002' && param.kikakuId === '213131') {
        for (const komokuId of Object.values(PatientIdInputKomokuId)) {
          const dsn002Inf = {
            komokuId: komokuId,
            inputEnabled: false,
          }
          response.inputControlList.push(dsn002Inf)
        }
      }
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

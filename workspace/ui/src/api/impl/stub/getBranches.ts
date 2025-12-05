import { GetRequest, GetResponse } from '@/types/getBranches'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'
import { mdiElevatorPassengerOffOutline } from '@mdi/js'

/**
 * 支店リスト取得 API スタブ
 */
export class GetBranchesStub implements Http<GetRequest, GetResponse> {
  /**
   * 支店リスト取得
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
      lst_stn_inf: [],
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('getBranches_stub')
    if (!!!stub || stub === '1') {
      if(['1','2','3','4'].includes(param.bu_no)){
        response.lst_stn_inf = [
          {
            stn_no: '111111',
            stn_nm: 'A支店',
          },
          {
            stn_no: '222222',
            stn_nm: 'B支店',
          },

        ]
      }else if(param.bu_no==='5'){
        response.lst_stn_inf = [
          {
            stn_no: '333333',
            stn_nm: 'C支店支店支店支店支店支店支店支店',
          },
        ]
      }else if(param.bu_no==='6'){
        response.lst_stn_inf = [
          {
            stn_no: '444444',
            stn_nm: 'D支店支店支店支店支店支店支店支店',
          },
        ]
      }
      else{
         response.lst_stn_inf = [
          
          {
            stn_no: '55555',
            stn_nm: 'E支店支店支店支店支店支店支店支店',
          },
         ]
      }
      
    }
    // 0件
    else if (stub === '2') {
      response.nb_err_cod = '404'
    }
    //システムエラー
    else if (stub == '5') {
      response.nb_err_cod = '500'
    }
    //リクエストエラー
    else if(stub == '6'){
      response.nb_err_cod ='400'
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

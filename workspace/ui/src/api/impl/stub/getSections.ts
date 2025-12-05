import { GetRequest, GetResponse } from '@/types/getSections'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 課リスト取得 API スタブ
 */
export class GetSectionsStub implements Http<GetRequest, GetResponse> {
  /**
   * 課リスト取得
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
      lst_ka_inf: [],
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('getSections_stub')
    if (!!!stub || stub === '1') {
      if(param.stn_cod==='111111'){
         response.lst_ka_inf = [
          {
            ka_cod: '111111',
            ka_nm: 'AA課',
          },
         ]
      }
      else if(param.stn_cod==='222222'){
        response.lst_ka_inf = [
          {
            ka_cod: '222222',
            ka_nm: 'BB課',
          },
        ]
      }
      else if(param.stn_cod==='333333'){
        response.lst_ka_inf = [
          {
            ka_cod: '333333',
            ka_nm: 'CC課',
          },
        ]
        
      }else{
        response.lst_ka_inf = [
          {
            ka_cod: '444444',
            ka_nm: 'DD課',
          },
          {
            ka_cod: '555555',
            ka_nm: 'EE課',
          },
        ]
      }  
    }
    //リクエストエラー
    else if(stub =='3'){
      response.nb_err_cod ='400'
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

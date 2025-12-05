import { GetRequest, GetResponse } from '@/types/getSPSaleAchiveListCsv'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'
import { ResponseBase } from '@/types/http'
import { AxiosResponse } from 'axios'

/**
 * 一覧CSV出力 API スタブ
 */
export class GetStatusListCsvStub
  implements Http<GetRequest, GetResponse>
{
  /**
   * 一覧CSV出力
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
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('getSPSaleAchiveListCsv_stub')
    //正常終了
    if (!!!stub || stub === '1') {
      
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

  async getFile(url: string, param?: GetRequest | undefined): Promise<AxiosResponse<GetResponse>> {
      await wait(1000);

      const data:GetResponse ={
        nb_err_cod:'200',
        err_msg:'',
        err_level:''
      }

      // cookie値によりレスポンスの場合分け
    const stub = getValue('getSPSaleAchiveListCsv_stub')
    //正常終了
    
    let response:AxiosResponse<GetResponse> ={
      data,
      status:200,
      statusText:'OK',
      headers:{
        'content-disposition':'attachment; filename="dummy.csv"',
        'content-type':'text/csv',
      },
      config:{} as any,
      request:{},
    }
 
    // 0件
    if (stub === '4') {
      response ={
        ...response,
        data:{...data,nb_err_cod:'404'},
        status:404,
        statusText:'Not Found'
      }
    }
    //システムエラー
    else if (stub == '5') {
      response = {
        ...response,
        data: { ...data, nb_err_cod: '500' },
        status: 500,
        statusText: 'Internal Server Error',
      };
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

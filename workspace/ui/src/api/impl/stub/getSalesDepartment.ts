import { GetRequest, GetResponse } from '@/types/getSalesDepartment'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 営業部リスト取得 API スタブ
 */
export class GetSalesDepartmentStub implements Http<GetRequest, GetResponse> {
  /**
   * 営業部リスト取得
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
      lst_bu_inf: [],
      err_msg: '',
      err_level: '',
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('sales_department_stub')
    // 複数件
    if (!stub || stub == '1' ) {
      const cnt = 5
      // 名称短め
      console.log('param ksh_no' ,param.ksh_no)
      if( ['1','2','3','4','5'].includes(param.ksh_no)){
        for (let index = 0; index < cnt; index++) {
          response.lst_bu_inf.push({
            bu_no: (index + 1).toString(),
            bu_nm: '営業部テスト' + (index + 1),
          })
        }
      }else if(['6','7','8','9','10'].includes(param.ksh_no)){
        // 名称長め
        for (let index = 0; index < cnt; index++) {
          response.lst_bu_inf.push({
            bu_no: (index + cnt + 1).toString(),
            bu_nm: '営業部テストテストテストテストテスト' + (index + 1),
          })
        }
      }else{
        response.lst_bu_inf.push({
            bu_no: '1',
            bu_nm: '営業部テスト',
          })
      }
      // if(param.ksh_no==='1'){
      //   response.lst_bu_inf.push({
      //       bu_no: '1',
      //       bu_nm: '営業部テスト1',
      //     })
      // }
      // else if(param.ksh_no==='2' || param.ksh_no==='3' || param.ksh_no==='4' || param.ksh_no==='5'){
      //   response.lst_bu_inf.push({
      //       bu_no: '2',
      //       bu_nm: '営業部テスト2',
      //     })
      // }
        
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
      response.nb_err_cod = '400'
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

import { GetRequest, GetResponse } from '@/types/searchCustomer'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 得意先検索 API スタブ
 */
export class SearchCustomerStub implements Http<GetRequest, GetResponse> {
  /**
   * 得意先検索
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
      all_su: 0,
      sta_row: 0,
      end_row: 0,
      lst_tok_sst_inf: [],
      err_msg: '',
      err_level: '',
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('customer_stub')
    // 複数件
    if (!stub || stub === '1') {
      const ALL_SU = 70
      for (
        let index = param.offset;
        index < param.offset + param.limit;
        index++
      ) {
        response.lst_tok_sst_inf.push({
          tok_sst_cod: "000100" + index,
          tok_sst_nm:
            '得意先テストテストテストテストテスト' + (index + 1000000),
          tok_sst_adr: '住所テストテストテストテストテスト' + (index + 1000000),
          tok_tel_no:
            '電話番号テストテストテストテストテスト' + (index + 1000000),
          usr_ksh_nm:
            '株式会社テストテストテストテストテスト' + (index + 1000000),
          usr_egb_nm:
            '営業部テストテストテストテストテスト' + (index + 1000000),
          usr_bch_nm: '支店テストテストテストテストテスト' + (index + 1000000),
        })
        if (index >= ALL_SU) {
          break
        }
      }
      response.all_su = ALL_SU
      response.sta_row = param.offset
      response.end_row = param.offset + response.lst_tok_sst_inf.length - 1
    }
    // 0件
    else if (stub === '2') {
      response.nb_err_cod = '404'
    }
    //システムエラー
    else if (stub == '3'){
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

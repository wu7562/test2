import { GetRequest, GetResponse } from '@/types/getPatientIdSearch'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 納品可否明細(納品可否依頼入力)検索 API スタブ
 */
export class GetPatientIdSearchStub implements Http<GetRequest, GetResponse> {
  /**
   * 納品可否明細(納品可否依頼入力)検索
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
      nohin_inf: [],
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('getPatientIdSearch_stub')
    if (!!!stub || stub === '1') {
      if (param.kanja_id === '111111') {
        const inf = {
          nohin_iryo_nm: "東京総合病院",
          nohin_iryo_cod: "001700001",
          nohin_shinryo_nm: "血液内科",
          nohin_ishi_nm: "鈴木太郎",
          nb_sycd_new: "",
          jan_cod: "",
          nohin_yaku_nm: "",
          nohin_kkk_ryo: "",
          nohin_tokui_cod: "",
          nohin_shiten_tanto: "",
          nohin_tokui_tel: "",
          nohin_tokui_fax: "",
          nohin_end_nm: "",
          nohin_biko1: "",
          nohin_biko2: "",
          nohin_biko3: "",
          nohin_biko4: "",
          nohin_biko5: "",
          nohin_zen_kahi: "",
        }

        response.nohin_inf.push(inf)
      } else {
        const inf = {
          nohin_iryo_nm: "大阪総合病院",
          nohin_iryo_cod: "002700001",
          nohin_shinryo_nm: "血液内科",
          nohin_ishi_nm: "鈴木一郎",
          nb_sycd_new: "1037456010101",
          jan_cod: "4987770556707",
          nohin_yaku_nm: "レスタミンコーワ錠",
          nohin_kkk_ryo: "10mg/500錠",
          nohin_tokui_cod: "TOK0002",
          nohin_shiten_tanto: "大阪第二支店・佐藤",
          nohin_tokui_tel: "06-2345-6789",
          nohin_tokui_fax: "06-2345-6790",
          nohin_end_nm: "伊藤病院",
          nohin_biko1: "",
          nohin_biko2: "",
          nohin_biko3: "",
          nohin_biko4: "",
          nohin_biko5: "",
          nohin_zen_kahi: "納品可",
        }

        response.nohin_inf.push(inf)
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

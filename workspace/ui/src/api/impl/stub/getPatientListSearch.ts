import {
  GetRequest,
  GetResponse,
  PatientIdInfo,
} from '@/types/getPatientListSearch'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 一覧検索 API スタブ
 */
export class GetPatientListSearchStub implements Http<GetRequest, GetResponse> {
  /**
   * 一覧検索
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
      all_su: 0,
      sta_row: 0,
      end_row: 0,
      knj_inf: [],
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('getPatientListSearch_stub')
    if (!!!stub || stub === '1') {
      const inf = {
          knjjh_id: '111111',
          knjjh_iryokikan_mei: '○○病院',
          pt_id_for_hco: '777777',
          knjjh_initial: 'AA',
          ishi_mei: '医者太郎',
          knjjh_sex: '男性',
          knjjh_weight: '88.88',
          knjjh_birthday: '1999/01/01',
          shinryoka_mei: '内科',
          toyo_shoho_start_ymd: '2025/02/10',
          toyo_shoho_su: '10',
          toyo_shoho_ryo: '25',
          knjjh_dlt_fg: '未削除',
          trk_ymd: '2025/02/08',
      }
      const inf2 = {
          knjjh_id: '000001',
          knjjh_iryokikan_mei: '××病院',
          pt_id_for_hco: '000007',
          knjjh_initial: 'BB',
          ishi_mei: '医者花子',
          knjjh_sex: '女性',
          knjjh_weight: '48.88',
          knjjh_birthday: '1999/08/08',
          shinryoka_mei: '外科',
          toyo_shoho_start_ymd: '2025/02/11',
          toyo_shoho_su: '20',
          toyo_shoho_ryo: '50',
          knjjh_dlt_fg: '削除済み',
          trk_ymd: '2025/02/08',
      }
      const inf3 = {
          knjjh_id: '100001',
          knjjh_iryokikan_mei: '△△病院',
          pt_id_for_hco: '100007',
          knjjh_initial: 'CC',
          ishi_mei: '医者三郎',
          knjjh_sex: '不明',
          knjjh_weight: '60.00',
          knjjh_birthday: '2000/01/01',
          shinryoka_mei: '小児科',
          toyo_shoho_start_ymd: '2025/02/12',
          toyo_shoho_su: '5',
          toyo_shoho_ryo: '10',
          knjjh_dlt_fg: '削除済み',
          trk_ymd: '2025/02/08',
      }
      for (let i = 0; i < 10; i++) {
        response.knj_inf.push(inf)
        response.knj_inf.push(inf2)
        response.knj_inf.push(inf3)
      }
      response.all_su = 120
    }
    else if (stub === '2') {
      // サンプル患者データ
      const basePatients: PatientIdInfo[] = [
        {
          knjjh_id: '111111',
          knjjh_iryokikan_mei: '○○病院',
          pt_id_for_hco: '777777',
          knjjh_initial: 'AA',
          ishi_mei: '医者太郎',
          knjjh_sex: '男性',
          knjjh_weight: '88.88',
          knjjh_birthday: '1999/01/01',
          shinryoka_mei: '内科',
          toyo_shoho_start_ymd: '2025/02/10',
          toyo_shoho_su: '10',
          toyo_shoho_ryo: '25',
          knjjh_dlt_fg: '未削除',
          trk_ymd: '2025/02/08',
        },
        {
          knjjh_id: '000001',
          knjjh_iryokikan_mei: '××病院',
          pt_id_for_hco: '000007',
          knjjh_initial: 'BB',
          ishi_mei: '医者花子',
          knjjh_sex: '女性',
          knjjh_weight: '48.88',
          knjjh_birthday: '1999/08/08',
          shinryoka_mei: '外科',
          toyo_shoho_start_ymd: '2025/02/11',
          toyo_shoho_su: '20',
          toyo_shoho_ryo: '50',
          knjjh_dlt_fg: '削除済み',
          trk_ymd: '2025/02/08',
        },
        {
          knjjh_id: '100001',
          knjjh_iryokikan_mei: '△△病院',
          pt_id_for_hco: '100007',
          knjjh_initial: 'CC',
          ishi_mei: '医者三郎',
          knjjh_sex: '不明',
          knjjh_weight: '60.00',
          knjjh_birthday: '2000/01/01',
          shinryoka_mei: '小児科',
          toyo_shoho_start_ymd: '2025/02/12',
          toyo_shoho_su: '5',
          toyo_shoho_ryo: '10',
          knjjh_dlt_fg: '削除済み',
          trk_ymd: '2025/02/08',
        },
      ]

      // 全件数
      const ALL_SU = 1000
      const offset = param.offset // ← フロントからの offset
      const limit = param.limit // ← フロントからの limit

      // sta_row, end_row 計算
      response.all_su = ALL_SU
      response.sta_row = offset
      response.end_row = Math.min(offset + limit - 1, ALL_SU)

      // offset ~ end_row のデータ生成
      for (let i = offset; i <= response.end_row; i++) {
        const base = basePatients[i % basePatients.length]
        response.knj_inf.push({
          ...base,
          pt_id_for_hco: `${base.pt_id_for_hco}_${i}`,
          knjjh_initial: `${base.knjjh_initial}${i}`,
        })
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
     else if (stub === '6') {
      response.nb_err_cod = '400'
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

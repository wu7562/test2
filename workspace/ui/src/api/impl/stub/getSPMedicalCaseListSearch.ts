import { GetRequest, GetResponse } from '@/types/getSPMedicalCaseListSearch'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 一覧検索 API スタブ
 */
export class GetSPMedicalCaseListSearchStub
  implements Http<GetRequest, GetResponse>
{
  /**
   * 一覧検索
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
      all_su: 0,
      sta_row: 0,
      end_row: 0,
      sph_inf: [],
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('getSPMedicalCaseListSearch_stub')
    if (!!!stub || stub === '1') {
      const inf = {
        i_dpy_bno: '000001',
        i_dpy_kno_gb: '000001',
        i_dpy_no: '000001',
        i_dpy_lno: '1',
        i_uriage_ymd: '2025/08/01',
        i_knjjh_id: '000002',
        i_maker_id: '000003',
        i_toyo_count: '4',
        i_toyo_ymd: '2025/08/01',
        i_toyo_vial_count: '5',
        i_next_toyo_ymd: '2025/08/01',
        i_shoho_days: '6',
        i_shohosen_ukewatashi_ymd: '2025/08/01',
        i_spnohin_his_status: '1',
        i_email_send_status: '1',
        i_spnohin_his_trk_ymd: '2025/08/01',
        i_spnohin_his_hnk_ymd: '2025/08/01',
        i_spnohin_his_hsh_ymd: '2025/08/01',
      }
      const inf2 = {
        i_dpy_bno: '100001',
        i_dpy_kno_gb: '100001',
        i_dpy_no: '100001',
        i_dpy_lno: '1',
        i_uriage_ymd: '2025/08/01',
        i_knjjh_id: '100002',
        i_maker_id: '100003',
        i_toyo_count: '9',
        i_toyo_ymd: '2025/08/01',
        i_toyo_vial_count: '8',
        i_next_toyo_ymd: '2025/08/01',
        i_shoho_days: '7',
        i_shohosen_ukewatashi_ymd: '2025/08/01',
        i_spnohin_his_status: '3',
        i_email_send_status: '2',
        i_spnohin_his_trk_ymd: '2025/08/01',
        i_spnohin_his_hnk_ymd: '2025/08/01',
        i_spnohin_his_hsh_ymd: '2025/08/01',
      }
      for (let i = 0; i < 25; i++) {
        response.sph_inf.push(inf)
        response.sph_inf.push(inf2)
      }
      response.all_su = 1000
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

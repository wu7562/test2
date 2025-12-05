import { GetRequest, GetResponse } from '@/types/getNohinKahiHandan'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 納品可否判定 API スタブ
 */
export class GetNohinKahiHandanStub implements Http<GetRequest, GetResponse> {
  async get(url: string, param: GetRequest): Promise<GetResponse> {
    // 1000ミリ秒待つ
    await wait(1000)

    // デフォルトレスポンス 定義
    const response: GetResponse = {
      nb_err_cod: '200' as any,
      err_msg: '',
      err_level: '',
      i_knjjh_id: '',
      i_knjjh_initial: '',
      i_knjjh_gender: '',
      i_knjjh_weight: '',
      i_knjjh_birth_date: '',
      i_shoho_moto_shisetsu_name: '',
      i_shoho_moto_dcf_cod: '',
      i_medical_no: '',
      i_sinryoka_nm: '',
      i_dr: '',
      i_dr_dcf_cod: '',
      i_drug_nm: '',
      i_yakuzai_jan_code: '',
      i_kikaku_yoryo: '',
      i_ord_su: '',
      i_ju_hacchu_ymd: '',
      i_kibo_shoho_yotei_ymd: '',
      i_kibo_nohin_ymd: '',
      i_nohin_yotei_ymd: '',
      i_toyo_yotei_ymd: '',
      i_toyo_nissu: '',
      i_toyo_vial_count: '',
      i_nohin_tokui_cod: '',
      i_nohin_name: '',
      i_suzuken_name: '',
      i_fax_no: '',
      i_end_user_sst: '',
      i_biko_1: '',
      i_biko_2: '',
      i_biko_3: '',
      i_biko_4: '',
      i_biko_5: '',
      i_sp_chumon_status: '',
      i_honin_kahi_handan_kekka: '',
      i_email_send_status: '',
      i_knjjh_trk_ymd: '',
      i_knjjh_hnk_ymd: '',
      i_knjjh_hsh_ymd: '',
    }

    // cookie値によりレスポンスを切り替え
    const stub = getValue('getNohinKahiHandan_stub')
    const reqparam = decodeRequestParameter(param.requestparameter)

    // 正常データ
    if (!!!stub || stub === '1') {
      response.i_knjjh_id = '111111'
      response.i_knjjh_initial = 'AA'
      response.i_knjjh_gender = '0'
      response.i_knjjh_weight = '80'
      response.i_knjjh_birth_date = '1999/01/01'
      response.i_shoho_moto_shisetsu_name = '〇〇病院'
      response.i_shoho_moto_dcf_cod = '333333'
      response.i_medical_no = '111111'
      response.i_sinryoka_nm = '内科'
      response.i_dr = '医者太郎'
      response.i_dr_dcf_cod = '666666'
      response.i_yakuzai_jan_code = '000001'
      response.i_kikaku_yoryo = '2'
      response.i_ord_su = '5'
      response.i_ju_hacchu_ymd = '2025/08/26'
      response.i_kibo_shoho_yotei_ymd = '20250730'
      response.i_kibo_nohin_ymd = '2025/07/30'
      response.i_nohin_yotei_ymd = '2025/07/30'
      response.i_toyo_yotei_ymd = '2025/07/30'
      response.i_toyo_nissu = '10'
      response.i_nohin_tokui_cod = '1111111'
      response.i_nohin_name = '納品先A'
      response.i_suzuken_name = 'スズケン1'
      response.i_fax_no = '000-0000-0000'
      response.i_end_user_sst = 'エンド施設1'
      response.i_biko_1 = '111111111111111111'
      response.i_biko_2 = '22222222222222222'
      response.i_biko_3 = '33333333333333333333'
      response.i_biko_4 = '444444444444444444'
      response.i_biko_5 = '555555555555555555'
    }
    // 0件
    else if (stub === '4') {
      response.nb_err_cod = '404' as any
    }
    // システムエラー
    else if (stub === '5') {
      response.nb_err_cod = '500' as any
    }
    // タイムアウト
    else if (stub === '11') {
      response.nb_err_cod = '-1' as any
    }
    // ネットワークエラー
    else if (stub === '12') {
      response.nb_err_cod = '-3' as any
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

/**
 * リクエストパラメータをデコードする関数
 * @param encoded Base64URLエンコードされた文字列
 * @returns デコードされたオブジェクト
 */
function decodeRequestParameter(
  encoded: string
): { i_order_id: string } | null {
  if (!encoded) return null
  const base64 = encoded
    .replace(/-/g, '+')
    .replace(/_/g, '/')
    .padEnd(encoded.length + ((4 - (encoded.length % 4)) % 4), '=')
  try {
    const decoded = atob(base64)
    return JSON.parse(decoded)
  } catch (e) {
    console.error('デコード失敗', e)
    return null
  }
}

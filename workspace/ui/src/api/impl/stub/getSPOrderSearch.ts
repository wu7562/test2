import { GetRequest, GetResponse } from '@/types/getSPOrderSearch'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 一覧検索 API スタブ
 */
export class GetSPOrderSearchStub implements Http<GetRequest, GetResponse> {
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
      i_sp_chumon_id: '',
      i_knjjh_id: '',
      i_kikaku_id: '',
      i_shoho_moto_shisetsu_name: '',
      i_shoho_moto_dcf_cod: '',
      i_dr: '',
      i_dr_dcf_cod: '',
      i_yakuzai_jan_code: '',
      i_suryo: '',
      i_kikaku_yoryo: '',
      i_kibo_shoho_yotei_ymd: '',
      i_nohin_yotei_ymd: '',
      i_toyo_yotei_ymd: '',
      i_toyo_vial_count: '',
      i_kibo_nohin_ymd: '',
      i_tanto_chan_no: '',
      i_toyo_nissu: '',
      i_nohin_tokui_cod: '',
      i_nohin_name: '',
      i_suzuken_name: '',
      i_fax_no: '',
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

    // cookie値によりレスポンスの場合分け
    const stub = getValue('stubSPOrderSearch_stub')
    if (!!!stub || stub === '1') {
      const reqparam = decodeRequestParameter(param.requestparameter)
      if (reqparam?.sp_ord_id === '111111') {
        response.i_sp_chumon_id = '111111'
        response.i_knjjh_id = '111111'
        response.i_kikaku_id = '1'
        response.i_shoho_moto_shisetsu_name = '〇〇病院'
        response.i_shoho_moto_dcf_cod = '333333'
        response.i_dr = '医者太郎'
        response.i_dr_dcf_cod = '666666'
        response.i_yakuzai_jan_code = '000001'
        response.i_suryo = '5'
        response.i_kikaku_yoryo = '2'
        response.i_kibo_shoho_yotei_ymd = '20250730'
        response.i_nohin_yotei_ymd = '20250730'
        response.i_toyo_yotei_ymd = '20250730'
        response.i_toyo_vial_count = '88'
        response.i_kibo_nohin_ymd = '20250730'
        response.i_tanto_chan_no = '999999'
        response.i_toyo_nissu = '10'
        response.i_nohin_tokui_cod = '1111111'
        response.i_nohin_name = '納品先A'
        response.i_suzuken_name = 'スズケン1'
        response.i_fax_no = '000-0000-0000'
        response.i_biko_1 = '111111111111111111'
        response.i_biko_2 = '22222222222222222'
        response.i_biko_3 = '33333333333333333333'
        response.i_biko_4 = '444444444444444444'
        response.i_biko_5 = '555555555555555555'
        response.i_sp_chumon_status = '1'
        response.i_honin_kahi_handan_kekka = '1'
        response.i_email_send_status = '0'
        response.i_knjjh_trk_ymd = '20250730'
        response.i_knjjh_hnk_ymd = '20250730'
        response.i_knjjh_hsh_ymd = '20250730'
      } else if (reqparam?.sp_ord_id === '999999') {
        response.i_sp_chumon_id = '999999'
        response.i_knjjh_id = '222222'
        response.i_kikaku_id = '2'
        response.i_shoho_moto_shisetsu_name = '××病院'
        response.i_shoho_moto_dcf_cod = '444444'
        response.i_dr = '医者次郎'
        response.i_dr_dcf_cod = '555555'
        response.i_yakuzai_jan_code = '000002'
        response.i_suryo = '22'
        response.i_kikaku_yoryo = '5'
        response.i_kibo_shoho_yotei_ymd = '20250730'
        response.i_nohin_yotei_ymd = '20250730'
        response.i_toyo_yotei_ymd = '20250730'
        response.i_toyo_vial_count = '88'
        response.i_kibo_nohin_ymd = '20250730'
        response.i_tanto_chan_no = '999999'
        response.i_toyo_nissu = '10'
        response.i_nohin_tokui_cod = '1111111'
        response.i_nohin_name = '納品先B'
        response.i_suzuken_name = 'スズケン2'
        response.i_fax_no = '111-1111-1111'
        response.i_biko_1 = '111111111111111111'
        response.i_biko_2 = '22222222222222222'
        response.i_sp_chumon_status = '1'
        response.i_honin_kahi_handan_kekka = '2'
        response.i_email_send_status = '3'
        response.i_knjjh_trk_ymd = '20250730'
        response.i_knjjh_hnk_ymd = '20250730'
        response.i_knjjh_hsh_ymd = '20250730'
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

/**
 * リクエストパラメータをデコードする関数
 * @param encoded Base64URLエンコードされた文字列
 * @returns デコードされたオブジェクト
 */
function decodeRequestParameter(encoded: string): { sp_ord_id: string } | null {
  if (!encoded) return null
  // Base64URL → Base64
  const base64 = encoded
    .replace(/-/g, '+')
    .replace(/_/g, '/')
    .padEnd(encoded.length + ((4 - (encoded.length % 4)) % 4), '=')
  // デコード
  const decoded = atob(base64)
  // 文字列をJSONとしてパース
  // ただしrpJsonの形式が不正なので、正規表現で修正
  const jsonStr = decoded
  try {
    return JSON.parse(jsonStr)
  } catch (e) {
    console.error('デコード失敗', e, jsonStr)
    return null
  }
}

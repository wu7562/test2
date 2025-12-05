import { GetRequest, GetResponse } from '@/types/getSPSaleAchiveSearch'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 一覧検索 API スタブ
 */
export class GetSPSaleAchiveSearchStub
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
      i_dpy_bno: '',
      i_dpy_kNo_gb: '',
      i_dpy_no: '',
      i_dpy_lno: '',
      i_uriage_ymd: '',
      i_knjjh_id: '',
      i_knjjh_inp_ymd: '',
      i_yakuzai_nm: '',
      i_kikaku_yoryo: '',
      i_suryo: '',
      i_nohin_yotei_ymd: '',
      i_nohin_ymd: '',
      i_ope_select: '',
      i_all_return: '',
      i_ret_suryo: '',
      i_ret_reason: '',
      i_all_cancel: '',
      i_ccl_suryo: '',
      i_ccl_reason: '',
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('stubSPSaleAchiveSearch_stub')
    if (!!!stub || stub === '1') {
      const reqparam = decodeRequestParameter(param.requestparameter)
      if (reqparam?.i_dpy_bno === '000001') {
        response.i_dpy_bno = '000001'
        response.i_dpy_kNo_gb = '000001'
        response.i_dpy_no = '000001'
        response.i_dpy_lno = '000001'
        response.i_uriage_ymd = '20250731'
        response.i_knjjh_id = '000014'
        response.i_knjjh_inp_ymd = '20250820'
        response.i_yakuzai_nm = '薬剤A'
        response.i_kikaku_yoryo = '規格A'
        response.i_suryo = '10'
        response.i_nohin_yotei_ymd = '20250731'
        response.i_nohin_ymd = '20250731'
        response.i_ope_select = '1'
        response.i_all_return = '0'
        response.i_ret_suryo = '0'
        response.i_ret_reason = ''
        response.i_all_cancel = '0'
        response.i_ccl_suryo = '0'
        response.i_ccl_reason = ''
      } else if (reqparam?.i_dpy_bno === '100001') {
        response.i_dpy_bno = '100001'
        response.i_dpy_kNo_gb = '100001'
        response.i_dpy_no = '100001'
        response.i_dpy_lno = '100001'
        response.i_uriage_ymd = '20250731'
        response.i_knjjh_id = '000014'
        response.i_knjjh_inp_ymd = '20250821'
        response.i_yakuzai_nm = '薬剤A'
        response.i_kikaku_yoryo = '規格A'
        response.i_suryo = '10'
        response.i_nohin_yotei_ymd = '20250731'
        response.i_nohin_ymd = '20250731'
        response.i_ope_select = '1'
        response.i_all_return = '0'
        response.i_ret_suryo = '0'
        response.i_ret_reason = ''
        response.i_all_cancel = '0'
        response.i_ccl_suryo = '0'
        response.i_ccl_reason = ''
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
function decodeRequestParameter(encoded: string): { i_dpy_bno: string } | null {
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

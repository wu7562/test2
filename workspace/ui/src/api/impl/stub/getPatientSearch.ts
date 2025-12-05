import { GetRequest, GetResponse } from '@/types/getPatientSearch'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 入力画面初期表示 API スタブ
 */
export class GetPatientSearchStub implements Http<GetRequest, GetResponse> {
  /**
   * 入力画面初期表示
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
      i_knjjh_id: '',
      i_kikaku_id: '',
      i_knjjh_iryokikan_dcf: '',
      i_knjjh_iryokikan_nm: '',
      i_knjjh_toyoseihin_jan_cod: '',
      i_knjjh_yakuzai_nm: '',
      i_knjjh_innaishikibetsu_number: '',
      i_knjjh_initial: '',
      i_knjjh_ishi_dcf: '',
      i_knjjh_shuji: '',
      i_pt_id_for_hco: '',
      i_knjjh_sex: '',
      i_knjjh_weight: '',
      i_knjjh_birthday: '',
      i_knjjh_sinryoka_nm: '',
      i_knjjh_toyo_st_ymd: '',
      i_knjjh_toyo_honsu: '',
      i_knjjh_toyo_ryo_kai_days: '',
      i_knjjh_biko_1: '',
      i_knjjh_biko_2: '',
      i_knjjh_biko_3: '',
      i_knjjh_biko_4: '',
      i_knjjh_biko_5: '',
      i_email_send_status: '',
      i_knjjh_dlt_fg: '',
      i_knjjh_trk_ymd: '',
      i_knjjh_hnk_ymd: '',
      i_knjjh_hsh_ymd: '',
      i_sesshuzumi_wakuchin_mei: '',
      i_sesshuzumi_wakuchin_umu: '',
      i_chiryoreki_mei: '',
      i_chiryoreki_umu: '',
      i_kensa_1_mei: '',
      i_kensa_1_umu: '',
      i_kensa_2_mei: '',
      i_kensa_2_umu: '',
      i_trk_ymd: '',
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('getPatientSearch_stub')
    // 閲覧モード
    if (!!!stub || stub === '1') {
      const reqparam = decodeRequestParameter(param.requestparameter)
      if (
        reqparam?.i_knjjh_id === '111111' &&
        reqparam?.i_kikaku_id === '222222'
      ) {
        response.i_knjjh_id = '111111'
        response.i_kikaku_id = '222222'
        response.i_knjjh_iryokikan_dcf = '333333'
        response.i_knjjh_iryokikan_nm = '〇〇病院'
        response.i_knjjh_toyoseihin_jan_cod = '444444'
        response.i_knjjh_yakuzai_nm = 'A薬品'
        response.i_knjjh_innaishikibetsu_number = '555555'
        response.i_knjjh_initial = 'AA'
        response.i_knjjh_ishi_dcf = '666666'
        response.i_knjjh_shuji = '医者太郎'
        response.i_pt_id_for_hco = '777777'
        response.i_knjjh_sex = '1'
        response.i_knjjh_weight = '88.88'
        response.i_knjjh_birthday = '19990101'
        response.i_knjjh_sinryoka_nm = '内科'
        response.i_knjjh_toyo_st_ymd = '20250825'
        response.i_knjjh_toyo_honsu = '10'
        response.i_knjjh_toyo_ryo_kai_days = '8'
        response.i_knjjh_biko_1 =
          '111111111111111111111111111111111111111111111111111111111111'
        response.i_knjjh_biko_2 =
          '222222222222222222222222222222222222222222222222222222222222'
        response.i_knjjh_biko_3 =
          '333333333333333333333333333333333333333333333333333333333333'
        response.i_knjjh_biko_4 =
          '444444444444444444444444444444444444444444444444444444444444'
        response.i_knjjh_biko_5 =
          '555555555555555555555555555555555555555555555555555555555555'
        response.i_email_send_status = '0'
        response.i_knjjh_dlt_fg = '0'
        response.i_knjjh_trk_ymd = '20250208'
        response.i_knjjh_hnk_ymd = '20250208'
        response.i_knjjh_hsh_ymd = '20250208'
        response.i_sesshuzumi_wakuchin_mei = 'インフルエンザワクチン'
        response.i_sesshuzumi_wakuchin_umu = '1'
        response.i_chiryoreki_mei = '高血圧治療'
        response.i_chiryoreki_umu = '1'
        response.i_kensa_1_mei = '血液検査'
        response.i_kensa_1_umu = '1'
        response.i_kensa_2_mei = '尿検査'
        response.i_kensa_2_umu = '0'
        response.i_trk_ymd = '20250208'
      } else if (
        reqparam?.i_knjjh_id === '000001' &&
        reqparam?.i_kikaku_id === '000002'
      ) {
        response.i_knjjh_id = '000001'
        response.i_kikaku_id = '000002'
        response.i_knjjh_iryokikan_dcf = '000003'
        response.i_knjjh_iryokikan_nm = '××病院'
        response.i_knjjh_toyoseihin_jan_cod = '000004'
        response.i_knjjh_yakuzai_nm = 'B薬品'
        response.i_knjjh_innaishikibetsu_number = '000005'
        response.i_knjjh_initial = 'BB'
        response.i_knjjh_ishi_dcf = '000006'
        response.i_knjjh_shuji = '医者花子'
        response.i_pt_id_for_hco = '000007'
        response.i_knjjh_sex = '2'
        response.i_knjjh_weight = '48.88'
        response.i_knjjh_birthday = '19990808'
        response.i_knjjh_sinryoka_nm = '耳鼻咽喉科'
        response.i_knjjh_toyo_st_ymd = '20250825'
        response.i_knjjh_toyo_honsu = '20'
        response.i_knjjh_toyo_ryo_kai_days = '20'
        response.i_knjjh_biko_1 = '1'
        response.i_knjjh_biko_2 = '2'
        response.i_email_send_status = '1'
        response.i_knjjh_dlt_fg = '0'
        response.i_knjjh_trk_ymd = '20250208'
        response.i_knjjh_hnk_ymd = '20250208'
        response.i_knjjh_hsh_ymd = '20250208'
        response.i_sesshuzumi_wakuchin_mei = ''
        response.i_sesshuzumi_wakuchin_umu = '0'
        response.i_chiryoreki_mei = ''
        response.i_chiryoreki_umu = '0'
        response.i_kensa_1_mei = ''
        response.i_kensa_1_umu = '0'
        response.i_kensa_2_mei = ''
        response.i_kensa_2_umu = '0'
        response.i_trk_ymd = '20250208'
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
function decodeRequestParameter(
  encoded: string
): { i_knjjh_id: string; i_kikaku_id: string } | null {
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
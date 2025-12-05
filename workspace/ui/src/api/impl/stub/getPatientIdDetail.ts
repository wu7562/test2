import { GetRequest, GetResponse } from '@/types/getPatientIdDetail'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 入力画面初期表示 API スタブ
 */
export class GetPatientIdDetailStub implements Http<GetRequest, GetResponse> {
  async get(url: string, param: GetRequest): Promise<GetResponse> {
    // 1000ミリ秒待つ
    await wait(1000)
    console.log(
      '【GetPatientIdDetailStubが受信したリクエストパラメータ】',
      JSON.stringify(param, null, 2)
    )

    // レスポンス定義（初期値）
    const response: GetResponse = {
      nb_err_cod: '200',
      err_msg: '',
      err_level: '',

      knjjh_id: '',
      knjjh_iryokikan_mei: '',
      knjjh_iryokikan_dcf: '',
      shinryoka_mei: '',
      ishi_mei: '',
      pt_id_for_hco: '',
      knjjh_initial: '',
      knjjh_sex: '',
      knjjh_birthday: '',
      knjjh_weight: '',

      kensa_1_mei: '',
      kensa_1_umu: '',
      kensa_2_mei: '',
      kensa_2_umu: '',

      sesshuzumi_wakuchin_mei: '',
      sesshuzumi_wakuchin_umu: '',

      chiryoreki_mei: '',
      chiryoreki_umu: '',

      toyo_shoho_start_ymd: '',
      toyo_shoho_su: '',
      toyo_shoho_ryo: '',

      biko_1: '',
      biko_2: '',
      biko_3: '',
      biko_4: '',
      biko_5: '',
    }
    // cookie値によりレスポンスを切り替え
    const stub = getValue('getPatientIdDetail_stub')
    const knjjh_id = param.knjjh_id

    // サンプル1
    if ((!!!stub || stub === '1')&&knjjh_id === '111111') {
      response.knjjh_id = '111111'
      response.knjjh_iryokikan_mei = '〇〇病院'
      response.knjjh_iryokikan_dcf = '333333'
      response.shinryoka_mei = '内科'
      response.ishi_mei = '医者太郎'
      response.pt_id_for_hco = '777777'
      response.knjjh_initial = 'AAA'
      response.knjjh_sex = '男性'
      response.knjjh_birthday = '19990101'
      response.knjjh_weight = '88.88'

      response.kensa_1_mei = '血液検査'
      response.kensa_1_umu = '1'
      response.kensa_2_mei = '尿検査'
      response.kensa_2_umu = '0'

      response.sesshuzumi_wakuchin_mei = 'インフルエンザワクチン'
      response.sesshuzumi_wakuchin_umu = '1'

      response.chiryoreki_mei = '高血圧治療'
      response.chiryoreki_umu = '1'

      response.toyo_shoho_start_ymd = '20250825'
      response.toyo_shoho_su = '10'
      response.toyo_shoho_ryo = '8'

      response.biko_1 = ''
      response.biko_2 = ''
      response.biko_3 = ''
      response.biko_4 = ''
      response.biko_5 = ''
    }
    // サンプル2
    else if ((!!!stub || stub === '1')&&knjjh_id === '000001') {
      response.knjjh_id = '000001'
      response.knjjh_iryokikan_mei = '××病院'
      response.knjjh_iryokikan_dcf = '000003'
      response.shinryoka_mei = '耳鼻咽喉科'
      response.ishi_mei = '医者花子'
      response.pt_id_for_hco = '000007'
      response.knjjh_initial = 'BBB'
      response.knjjh_sex = '女性'
      response.knjjh_birthday = '19990808'
      response.knjjh_weight = '48.88'
      response.kensa_1_mei = '血液検査'
      response.kensa_1_umu = '0'
      response.kensa_2_mei = '尿検査'
      response.kensa_2_umu = '0'
      response.sesshuzumi_wakuchin_mei = 'AAAA'
      response.sesshuzumi_wakuchin_umu = '0'
      response.chiryoreki_umu = '0'
      response.chiryoreki_mei = '低血脂治療'
      response.toyo_shoho_start_ymd = '20250825'
      response.toyo_shoho_su = '20'
      response.toyo_shoho_ryo = '20'
      response.biko_1 = ''
      response.biko_2 = ''
      response.biko_3 = ''
      response.biko_4 = ''
      response.biko_5 = ''
    }
     else if ((!!!stub || stub === '1')&&knjjh_id === '100001') {
      response.knjjh_id = '100001'
      response.knjjh_iryokikan_mei = '△△病院'
      response.knjjh_iryokikan_dcf = '000004'
      response.shinryoka_mei = '耳鼻咽喉科'
      response.ishi_mei = '医者三郎'
      response.pt_id_for_hco = '000008'
      response.knjjh_initial = 'CCC'
      response.knjjh_sex = '不明'
      response.knjjh_birthday = '19990808'
      response.knjjh_weight = '48.88'
      response.kensa_1_mei = '血液検査'
      response.kensa_1_umu = '0'
      response.kensa_2_mei = '尿検査'
      response.kensa_2_umu = '0'
      response.sesshuzumi_wakuchin_mei = 'CCCC'
      response.sesshuzumi_wakuchin_umu = '0'
      response.chiryoreki_umu = '0'
      response.chiryoreki_mei = '低血脂治療'
      response.toyo_shoho_start_ymd = '20250825'
      response.toyo_shoho_su = '20'
      response.toyo_shoho_ryo = '20'
      response.biko_1 = ''
      response.biko_2 = ''
      response.biko_3 = ''
      response.biko_4 = ''
      response.biko_5 = ''
    }
    // 0件
    else if (stub === '4') {
      response.nb_err_cod = '404'
    }
    // システムエラー
    else if (stub === '5') {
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

/**
 * リクエストパラメータをデコードする関数
 */
function decodeRequestParameter(encoded: string): { knjjh_id: string } | null {
  if (!encoded) return null
  const base64 = encoded
    .replace(/-/g, '+')
    .replace(/_/g, '/')
    .padEnd(encoded.length + ((4 - (encoded.length % 4)) % 4), '=')
  const decoded = atob(base64)
  try {
    return JSON.parse(decoded)
  } catch (e) {
    console.error('デコード失敗', e, decoded)
    return null
  }
}

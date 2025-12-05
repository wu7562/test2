import { GetRequest, GetResponse } from '@/types/getDeliveryRequestInit'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 納品可否初期表示 API スタブ
 */
export class GetDeliveryRequestInitStub implements Http<GetRequest, GetResponse> {
  /**
   * 納品可否初期表示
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
      kikaku_id: '',
      kikaku_mei: '',
      knjjh_id: '',
      nouhin_kahi_cd: '',
      nouhin_kahi: '',
      shoho_moto_iryokikan_name: '',
      shoho_moto_dcf_cod: '',
      shinryoka_mei: '',
      ishi_mei: '',
      nb_syhcd_new: '',
      jan_cod: '',
      seihin_mei: '',
      kikaku_yoryo: '',
      toyo_vial_count: '',
      juhachu_ymd: '',
      kibo_shoho_yotei_ymd: '',
      toyo_yotei_ymd: '',
      iraisakiheno_renraku: '',
      tok_cod: '',
      tok_ryk_mei_kj: '',
      shiten_tanto_mei: '',
      tok_tel_no: '',
      tok_fax_no: '',
      endoyuza_shisetsu_mei: '',
      nohin_kahi_handan_kekka_hosoku: '',
      biko1: '',
      biko2: '',
      biko3: '',
      biko4: '',
      biko5: '',
      knjjh_id_knjjh: '',
      shoho_moto_iryokikan_name_knjjh: '',
      shoho_moto_dcf_cod_knjjh: '',
      shinryoka_mei_knjjh: '',
      ishi_mei_knjjh: '',
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('getDeliveryRequestInit_stub')
    if (!!!stub || stub === '1') {
      if (param.nohinkahi_joho_id === '111111') {
        response.kikaku_id = '111111'
        response.kikaku_mei=  '〇〇企画'
        response.knjjh_id = '111112'
        response.nouhin_kahi_cd = '0'
        response.nouhin_kahi = '依頼'
        response.shoho_moto_iryokikan_name = '〇〇病院'
        response.shoho_moto_dcf_cod = '333333'
        response.shinryoka_mei = '〇〇科'
        response.ishi_mei = '医者太郎'
        response.nb_syhcd_new = '1037456010101'
        response.jan_cod = '4987087007039'
        response.seihin_mei = 'メジコン'
        response.kikaku_yoryo = '15mg/500錠'
        response.toyo_vial_count = '10'
        response.juhachu_ymd = '2025/07/30'
        response.kibo_shoho_yotei_ymd = '2025/07/31'
        response.toyo_yotei_ymd = '2025/08/01'
        response.iraisakiheno_renraku = ''
        response.tok_cod = 'TOK0001'
        response.tok_ryk_mei_kj = '納品先A'
        response.shiten_tanto_mei = 'スズケン支店・鈴木'
        response.tok_tel_no = '111-1111-1112'
        response.tok_fax_no = '111-1111-1113'
        response.endoyuza_shisetsu_mei = '伊藤病院'
        response.nohin_kahi_handan_kekka_hosoku = '補足'
        response.biko1 = ''
        response.biko2 = ''
        response.biko3 = ''
        response.biko4 = ''
        response.biko5 = ''
        response.knjjh_id_knjjh = '111119'
        response.shoho_moto_iryokikan_name_knjjh = '△△病院'
        response.shoho_moto_dcf_cod_knjjh = '333339'
        response.shinryoka_mei_knjjh = '△△科'
        response.ishi_mei_knjjh = '医者次郎'
      } else if (param.nohinkahi_joho_id === '999999') {
        response.kikaku_id = '111111'
        response.kikaku_mei=  '△△企画'
        response.knjjh_id = '222222'
        response.nouhin_kahi_cd = '1'
        response.nouhin_kahi = '納品可'
        response.shoho_moto_iryokikan_name = '〇〇病院'
        response.shoho_moto_dcf_cod = '333333'
        response.shinryoka_mei = '〇〇科'
        response.ishi_mei = '医者太郎'
        response.nb_syhcd_new = '1037456010101'
        response.jan_cod = '4987087007039'
        response.seihin_mei = 'メジコン'
        response.kikaku_yoryo = '15mg/500錠'
        response.toyo_vial_count = '10'
        response.juhachu_ymd = '2025/07/30'
        response.kibo_shoho_yotei_ymd = '2025/07/31'
        response.toyo_yotei_ymd = '2025/08/01'
        response.iraisakiheno_renraku = '111-1111-1111'
        response.tok_cod = 'TOK0002'
        response.tok_ryk_mei_kj = '納品先A'
        response.shiten_tanto_mei = 'スズケン支店・鈴木'
        response.tok_tel_no = '111-1111-1112'
        response.tok_fax_no = '111-1111-1113'
        response.endoyuza_shisetsu_mei = '伊藤病院'
        response.nohin_kahi_handan_kekka_hosoku = '補足'
        response.biko1 = ''
        response.biko2 = ''
        response.biko3 = ''
        response.biko4 = ''
        response.biko5 = ''
        response.knjjh_id_knjjh = '211119'
        response.shoho_moto_iryokikan_name_knjjh = '△△病院'
        response.shoho_moto_dcf_cod_knjjh = '333339'
        response.shinryoka_mei_knjjh = '△△科'
        response.ishi_mei_knjjh = '医者次郎'
      } else if (param.nohinkahi_joho_id === '888888') {
        response.kikaku_id = '111111'
        response.kikaku_mei=  '△△企画'
        response.knjjh_id = '333333'
        response.nouhin_kahi_cd = '2'
        response.nouhin_kahi = '差し戻し'
        response.shoho_moto_iryokikan_name = '〇〇病院'
        response.shoho_moto_dcf_cod = '333333'
        response.shinryoka_mei = '〇〇科'
        response.ishi_mei = '医者太郎'
        response.nb_syhcd_new = '1037456010101'
        response.jan_cod = '4987087007039'
        response.seihin_mei = 'メジコン'
        response.kikaku_yoryo = '15mg/500錠'
        response.toyo_vial_count = '10'
        response.juhachu_ymd = '2025/07/30'
        response.kibo_shoho_yotei_ymd = '2025/07/31'
        response.toyo_yotei_ymd = '2025/08/01'
        response.iraisakiheno_renraku = '222-2222-2222'
        response.tok_cod = 'TOK0002'
        response.tok_ryk_mei_kj = '納品先A'
        response.shiten_tanto_mei = 'スズケン支店・鈴木'
        response.tok_tel_no = '111-1111-1112'
        response.tok_fax_no = '111-1111-1113'
        response.endoyuza_shisetsu_mei = '伊藤病院'
        response.nohin_kahi_handan_kekka_hosoku = '補足'
        response.biko1 = ''
        response.biko2 = ''
        response.biko3 = ''
        response.biko4 = ''
        response.biko5 = ''
        response.knjjh_id_knjjh = '311119'
        response.shoho_moto_iryokikan_name_knjjh = '△△病院'
        response.shoho_moto_dcf_cod_knjjh = '333339'
        response.shinryoka_mei_knjjh = '△△科'
        response.ishi_mei_knjjh = '医者次郎'
      }else if (param.nohinkahi_joho_id === '777777') {
        response.kikaku_id = '111111'
        response.kikaku_mei=  '△△企画'
        response.knjjh_id = '444444'
        response.nouhin_kahi_cd = '3'
        response.nouhin_kahi = '削除済み'
        response.shoho_moto_iryokikan_name = '〇〇病院'
        response.shoho_moto_dcf_cod = '333333'
        response.shinryoka_mei = '〇〇科'
        response.ishi_mei = '医者太郎'
        response.nb_syhcd_new = '1037456010101'
        response.jan_cod = '4987087007039'
        response.seihin_mei = 'メジコン'
        response.kikaku_yoryo = '15mg/500錠'
        response.toyo_vial_count = '10'
        response.juhachu_ymd = '2025/07/30'
        response.kibo_shoho_yotei_ymd = '2025/07/31'
        response.toyo_yotei_ymd = '2025/08/01'
        response.iraisakiheno_renraku = '222-2222-2222'
        response.tok_cod = 'TOK0002'
        response.tok_ryk_mei_kj = '納品先A'
        response.shiten_tanto_mei = 'スズケン支店・鈴木'
        response.tok_tel_no = '111-1111-1112'
        response.tok_fax_no = '111-1111-1113'
        response.endoyuza_shisetsu_mei = '伊藤病院'
        response.nohin_kahi_handan_kekka_hosoku = '補足'
        response.biko1 = ''
        response.biko2 = ''
        response.biko3 = ''
        response.biko4 = ''
        response.biko5 = ''
        response.knjjh_id_knjjh = '311119'
        response.shoho_moto_iryokikan_name_knjjh = '△△病院'
        response.shoho_moto_dcf_cod_knjjh = '333339'
        response.shinryoka_mei_knjjh = '△△科'
        response.ishi_mei_knjjh = '医者次郎'
      }else {
        response.kikaku_id = '111111'
        response.kikaku_mei=  '〇〇企画'
        response.knjjh_id = '111111'
        response.nouhin_kahi_cd = '0'
        response.nouhin_kahi = '依頼'
        response.shoho_moto_iryokikan_name = '〇〇病院'
        response.shoho_moto_dcf_cod = '333333'
        response.shinryoka_mei = '〇〇科'
        response.ishi_mei = '医者太郎'
        response.nb_syhcd_new = '1037456010101'
        response.jan_cod = '4987087007039'
        response.seihin_mei = 'メジコン'
        response.kikaku_yoryo = '15mg/500錠'
        response.toyo_vial_count = '10'
        response.juhachu_ymd = '2025/07/30'
        response.kibo_shoho_yotei_ymd = '2025/07/31'
        response.toyo_yotei_ymd = '2025/08/01'
        response.iraisakiheno_renraku = ''
        response.tok_cod = 'TOK0001'
        response.tok_ryk_mei_kj = '納品先A'
        response.shiten_tanto_mei = 'スズケン支店・鈴木'
        response.tok_tel_no = '111-1111-1112'
        response.tok_fax_no = '111-1111-1113'
        response.endoyuza_shisetsu_mei = '伊藤病院'
        response.nohin_kahi_handan_kekka_hosoku = '補足'
        response.biko1 = ''
        response.biko2 = ''
        response.biko3 = ''
        response.biko4 = ''
        response.biko5 = ''
        response.knjjh_id_knjjh = '111119'
        response.shoho_moto_iryokikan_name_knjjh = '△△病院'
        response.shoho_moto_dcf_cod_knjjh = '333339'
        response.shinryoka_mei_knjjh = '△△科'
        response.ishi_mei_knjjh = '医者次郎'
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

import { GetRequest, GetResponse } from '@/types/getDeliveryRequestList'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 一覧検索 API スタブ
 */
export class GetDeliveryRequestListStub implements Http<GetRequest, GetResponse> {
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
      sp_nohin: [],
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('getDeliveryRequestList_stub')
    if (!!!stub || stub === '1') {
      const inf = {
        nohinkahi_joho_id: '111111',
        knjjh_id: '111112',
        kikaku_mei: '企画A',
        nohin_kahi_cd: 0,
        nohin_kahi: '依頼',
        trk_ymd: '2025/07/31',
        shoho_moto_iryokikan_mei: '医療機関A',
        shinryoka_mei: '〇〇科',
        ishi_mei: '医師A',
        seihin_mei: 'エヴキーザ',
        kikaku_yoryo: '点滴/345mg',
        toyo_vial_count: 5,
        kibo_shoho_yotei_ymd: '2025/08/15',
        tok_ryk_mei_kj: '納品先A',
        shiten_tanto_mei: '〇〇支店',
        tok_tel_no: '03-3456-7897',
        tok_fax_no: '03-3456-7899',
      }
      const inf2 = {
        nohinkahi_joho_id: '999999',
        knjjh_id: '222222',
        kikaku_mei: '企画B',
        nohin_kahi_cd: 1,
        nohin_kahi: '納品可',
        trk_ymd: '2025/08/01',
        shoho_moto_iryokikan_mei: '医療機関B',
        shinryoka_mei: '△△科',
        ishi_mei: '医師B',
        seihin_mei: 'エヴキーザ',
        kikaku_yoryo: '点滴/245mg',
        toyo_vial_count: 10,
        kibo_shoho_yotei_ymd: '2025/08/16',
        tok_ryk_mei_kj: '納品先B',
        shiten_tanto_mei: '△△支店',
        tok_tel_no: '03-3456-7898',
        tok_fax_no: '03-3456-7891',
      }
      const inf3 = {
        nohinkahi_joho_id: '888888',
        knjjh_id: '333333',
        kikaku_mei: '企画C',
        nohin_kahi_cd: 2,
        nohin_kahi: '差し戻し',
        trk_ymd: '2025/08/01',
        shoho_moto_iryokikan_mei: '医療機関C',
        shinryoka_mei: '△△科',
        ishi_mei: '医師C',
        seihin_mei: 'エヴキーザ',
        kikaku_yoryo: '点滴/245mg',
        toyo_vial_count: 10,
        kibo_shoho_yotei_ymd: '2025/08/16',
        tok_ryk_mei_kj: '納品先C',
        shiten_tanto_mei: '△△支店',
        tok_tel_no: '03-3456-7898',
        tok_fax_no: '03-3456-7891',
      }
      const inf4 = {
        nohinkahi_joho_id: '777777',
        knjjh_id: '444444',
        kikaku_mei: '企画D',
        nohin_kahi_cd: 3,
        nohin_kahi: '削除',
        trk_ymd: '2025/08/01',
        shoho_moto_iryokikan_mei: '医療機関C',
        shinryoka_mei: '△△科',
        ishi_mei: '医師D',
        seihin_mei: 'エヴキーザ',
        kikaku_yoryo: '点滴/245mg',
        toyo_vial_count: 10,
        kibo_shoho_yotei_ymd: '2025/08/16',
        tok_ryk_mei_kj: '納品先D',
        shiten_tanto_mei: '△△支店',
        tok_tel_no: '03-3456-7898',
        tok_fax_no: '03-3456-7891',
      }
      for (let i = 0; i < 10; i++) {
        response.sp_nohin.push(inf)
        response.sp_nohin.push(inf2)
        response.sp_nohin.push(inf3)
        response.sp_nohin.push(inf4)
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

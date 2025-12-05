import { GetRequest, GetResponse } from '@/types/getPatientList'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 一覧画面初期表示 API スタブ
 */
export class GetPatientListStub implements Http<GetRequest, GetResponse> {
  /**
   * 一覧画面初期表示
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
      lst_maker_inf: [],
      lst_medicine_inf: [],
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('getPatientList_stub')
    // MS
    if (!!!stub || stub === '1') {
      response.lst_maker_inf = [
        {
          mak_id: '000001',
          mak_nm: 'メーカーA',
        },
        {
          mak_id: '000002',
          mak_nm: 'メーカーB',
        },
        {
          mak_id: '000003',
          mak_nm: 'メーカーC',
        },
      ]
      response.lst_medicine_inf = [
        {
          sho_cd: '000001',
          med_nm: '薬剤1',
        },
        {
          sho_cd: '000002',
          med_nm: '薬剤2',
        },
        {
          sho_cd: '000003',
          med_nm: '薬剤3',
        },
        {
          sho_cd: '000004',
          med_nm: '薬剤4',
        },
      ]
    }
    // 営業部長
    else if (stub === '2') {
      response.lst_maker_inf = [
        {
          mak_id: '000001',
          mak_nm: 'メーカーA',
        },
        {
          mak_id: '000002',
          mak_nm: 'メーカーB',
        },
        {
          mak_id: '000003',
          mak_nm: 'メーカーC',
        },
      ]
      response.lst_medicine_inf = [
        {
          sho_cd: '000001',
          med_nm: '薬剤1',
        },
        {
          sho_cd: '000002',
          med_nm: '薬剤2',
        },
        {
          sho_cd: '000003',
          med_nm: '薬剤3',
        },
        {
          sho_cd: '000004',
          med_nm: '薬剤4',
        },
      ]
    }
    // 本部
    else if (stub === '3') {
      response.lst_maker_inf = [
        {
          mak_id: '',
          mak_nm: '',
        },
      ]
      response.lst_medicine_inf = [
        {
          sho_cd: '',
          med_nm: '',
        },
      ]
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

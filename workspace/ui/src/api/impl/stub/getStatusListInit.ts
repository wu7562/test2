import { GetRequest, GetResponse } from '@/types/getStatusListInit'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 状況一覧画面初期表示 API スタブ
 */
export class GetStatusListInitStub implements Http<GetRequest, GetResponse> {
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
      lst_ksh_inf: {
        ksh_cod: null,
        ksh_nm: null,
        hnk_flg: '0',
        def_flg: '0',
      },
      lst_bu_inf: {
        bu_cod: null,
        bu_nm: null,
        hnk_flg:'0',
        def_flg: '0',
      },
      lst_stn_inf: {
        stn_cod: null,
        stn_nm: null,
        hnk_flg: '0',
        def_flg: '0',
      },
      lst_ka_inf: {
        ka_cod: null,
        ka_nm: null,
        hnk_flg: '0',
        def_flg: '0',
      },
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('getStatusListInit_stub')
    // 営業部長、主管部長、副営業部長
    if ( stub === '1') {
      response.lst_ksh_inf = 
        {
          ksh_cod: '111111',
          ksh_nm: '会社A',
          hnk_flg: '1',
          def_flg: '1',
        }
      
      response.lst_bu_inf = 
        {
          bu_cod: '111111',
          bu_nm: '営業1',
          hnk_flg: '1',
          def_flg: '1',
        }
      
      response.lst_stn_inf = 
        {
          stn_cod: '111111',
          stn_nm: 'A支店',
          hnk_flg: '0',
          def_flg: '0',
        }
      
      response.lst_ka_inf = 
        {
          ka_cod: '111111',
          ka_nm: 'AA課',
          hnk_flg: '0',
          def_flg: '0',
        }
      
    }
    // 支店長、副支店長、営業所長
    else if (stub === '2') {
      response.lst_ksh_inf = 
        {
          ksh_cod: '222222',
          ksh_nm: '会社B',
          hnk_flg: '1',
          def_flg:'1',
        }
      
      response.lst_bu_inf = 
        {
          bu_cod: '222222',
          bu_nm: '営業2',
          hnk_flg:'1',
          def_flg: '1',
        }
    
      response.lst_stn_inf = 
        {
          stn_cod: '222222',
          stn_nm: 'B支店',
          hnk_flg: '1',
          def_flg: '1',
        }
      
      response.lst_ka_inf = 
        {
          ka_cod: '222222',
          ka_nm: 'BB課',
          hnk_flg:  '0',
          def_flg:  '0',
        }
      
     
    }
    // 統轄課長、MS、受入出向、契約社員
    else if (stub === '3') {
      response.lst_ksh_inf = 
        {
          ksh_cod: '333333',
          ksh_nm: '会社C',
          hnk_flg: '1',
          def_flg: '1',
        }
      
      response.lst_bu_inf = 
        {
          bu_cod: '333333',
          bu_nm: '営業3',
          hnk_flg: '1',
          def_flg: '1',
        }
      
      response.lst_stn_inf = 
        {
          stn_cod: '333333',
          stn_nm: 'C支店',
          hnk_flg: '1',
          def_flg: '1',
        }
      
      response.lst_ka_inf = 
        {
          ka_cod: '333333',
          ka_nm: 'CC課',
          hnk_flg: '0',
          def_flg: '1',
        }
      
    }
    //本部
    else if (!!!stub ||stub==='4'){
        response.lst_ksh_inf = 
        {
          ksh_cod: '444444',
          ksh_nm: '会社D',
          hnk_flg: '0',
          def_flg: '0',
        }
      
      response.lst_bu_inf = 
        {
          bu_cod: '444444',
          bu_nm: '営業4',
          hnk_flg:'0',
          def_flg:'0',
        }
      
      response.lst_stn_inf = 
        {
          stn_cod: '444444',
          stn_nm: 'D支店',
          hnk_flg:'0',
          def_flg:'0',
        }
      
      response.lst_ka_inf = 
        {
          ka_cod: '444444',
          ka_nm: 'DD課',
          hnk_flg:'0',
          def_flg:'0',
        }
      
    }
    //上記以外
    else if (stub==='5'){
        response.lst_ksh_inf = 
        {
          ksh_cod: '555555',
          ksh_nm: '会社E',
          hnk_flg: '1',
          def_flg: '1',
        }
      
      response.lst_bu_inf = 
        {
          bu_cod: '555555',
          bu_nm: '営業5',
          hnk_flg: '1',
          def_flg: '1',
        }
      
      response.lst_stn_inf = 
        {
          stn_cod: '555555',
          stn_nm: 'E支店',
          hnk_flg: '1',
          def_flg: '1',
        }
      
      response.lst_ka_inf = 
        {
          ka_cod: '555555',
          ka_nm: 'EE課',
          hnk_flg: '1',
          def_flg: '1',
        }
      
    }
    
    //レスポンスエラー
    else if (stub == '6') {
      response.nb_err_cod = '404'
    }
    //システムエラー
    else if (stub == '7') {
      response.nb_err_cod = '500'
    }
    // リクエストエラー
    else if (stub === '8') {
      response.nb_err_cod = '400'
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

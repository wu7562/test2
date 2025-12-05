import { GetRequest, GetResponse } from '@/types/getSPMedicalCaseInit'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 症例明細画面初期表示 API スタブ
 */
export class GetSPMedicalCaseInitStub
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
      /**企画ID */
      kikaku_id:'',
      /**企画名 */
      kikaku_mei:'',
      /** 患者ID */
      knjjh_id: '',
      /**処方元医療機関コード */
      shoho_moto_iryokikan_code:'',
      /** 処方元医療機関名 */
      shoho_moto_iryokikan_name:'',
      /**診療科名 */
      shinryoka_mei:'',
      /** 医師名 */
      ishi_mei: '',
      /** 製品名/規格/容量 */
      seihin_mei: '',
      /**注文数  */
      toyo_vial_count: '',
      /** 納品日 */
      nohin_ymd: '',
      /**納品可否判断情報内部ID */
      nohinkahi_joho_id:'',
      /**投与日 */
      toyo_ymd:'',
      /**投与日不明 */
      toyo_ymd_flg:'',
      /** 処方日 */
      shoho_ymd: '',
      /** 処方日不明 */
      shoho_ymd_flg: '',
      /** 投与(処方)回数 */
      toyo_cnt: '',
      /** 投与(処方)回数不明 */
      toyo_cnt_flg: '',
      /**投与(処方)量 */
      toyo_amt:'',
      /**処方日数 */
      shoho_days:'',
      /** 次回投与(処方)予定日 */
      next_toyo_ymd: '',
      /** 次回投与(処方)予定日不明 */
      next_toyo_ymd_flg: '',
      /**納品先施設名コード */
      tok_ryk_mei_kj_code:'',
      /** 納品先施設名 */
      tok_ryk_mei_kj: '',
      /** MRへの連絡 */
      mr_rnrk_zku: '',
      /** 備考1 */
      biko_1: '',
      /** 備考2 */
      biko_2: '',
      /** 備考3 */
      biko_3: '',
      /** 備考4 */
      biko_4: '',
      /** 備考5 */
      biko_5: '',
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('stubSPMedicalCaseSearch_stub')
    
    if ( !!!stub || stub === '1') 
    {   
      //症例未入力
      if(param.nohinkahi_joho_id==='6'){
        response.kikaku_id='111111'
        response.kikaku_mei='○○企画',
        response.knjjh_id= '66666',     
        response.shoho_moto_iryokikan_name='処方元医療機関名',   
        response.shoho_moto_iryokikan_code='12345' 
        response.shinryoka_mei='診療科A',      
        response.ishi_mei='医師A',    
        response.seihin_mei='エヴキーザ・点滴345mg',  
        response.toyo_vial_count= '10',    
        response.nohin_ymd= '20250901',   
        response.nohinkahi_joho_id='',
        response.toyo_ymd='20250901',
        response.toyo_ymd_flg='',
        response.shoho_ymd= '20250901',
        response.shoho_ymd_flg= '',
        response.toyo_cnt= '3',
        response.toyo_cnt_flg= '',     
        response.toyo_amt='3',    
        response.shoho_days='4',      
        response.next_toyo_ymd= '20250904',    
        response.next_toyo_ymd_flg= '',    
        response.tok_ryk_mei_kj= '薬局A', 
        response.tok_ryk_mei_kj_code='1234567'     
        response.mr_rnrk_zku= '',      
        response.biko_1= '',     
        response.biko_2= '',      
        response.biko_3= '',     
        response.biko_4= '',      
        response.biko_5= ''
      //症例情報入力済み
      }else if(param.nohinkahi_joho_id==='7'){
        response.kikaku_id='111111'  
        response.kikaku_mei='○○企画', 
        response.knjjh_id= '12345',     
        response.shoho_moto_iryokikan_name='処方元医療機関名',  
        response.shoho_moto_iryokikan_code='123456789'  
        response.shinryoka_mei='診療科1',      
        response.ishi_mei='医師1',    
        response.seihin_mei='製品名',  
        response.toyo_vial_count= '10',    
        response.nohin_ymd= '20250901', 
        response.nohinkahi_joho_id='1',
        response.toyo_ymd='20250910',
        response.toyo_ymd_flg='0',
        response.shoho_ymd= '20250910',
        response.shoho_ymd_flg= '0',
        response.toyo_cnt= '10',
        response.toyo_cnt_flg= '0',     
        response.toyo_amt='50',    
        response.shoho_days='10',      
        response.next_toyo_ymd= '20250930',    
        response.next_toyo_ymd_flg= '0',    
        response.tok_ryk_mei_kj= '薬局A',    
        response.tok_ryk_mei_kj_code='1234567'  
        response.mr_rnrk_zku= '',      
        response.biko_1= '',     
        response.biko_2= '',      
        response.biko_3= '',     
        response.biko_4= '',      
        response.biko_5= ''
      }else if(param.nohinkahi_joho_id==='8'){
        response.kikaku_id='222222'
        response.kikaku_mei='◇◇企画', 
        response.knjjh_id= '222222',     
        response.shoho_moto_iryokikan_name='処方元医療機関名',  
        response.shoho_moto_iryokikan_code='23456'  
        response.shinryoka_mei='診療科2',      
        response.ishi_mei='医師2',    
        response.seihin_mei='製品名',  
        response.toyo_vial_count= '10',    
        response.nohin_ymd= '20250901', 
        response.nohinkahi_joho_id='',  
        response.toyo_ymd='',
        response.toyo_ymd_flg='0',
        response.shoho_ymd= '',
        response.shoho_ymd_flg= '0',
        response.toyo_cnt= '',
        response.toyo_cnt_flg= '0',     
        response.toyo_amt='',    
        response.shoho_days='10',      
        response.next_toyo_ymd= '20250930',    
        response.next_toyo_ymd_flg= '0',    
        response.tok_ryk_mei_kj= '薬局A',    
        response.tok_ryk_mei_kj_code='1234567'  
        response.mr_rnrk_zku= '',      
        response.biko_1= '',     
        response.biko_2= '',      
        response.biko_3= '',     
        response.biko_4= '',      
        response.biko_5= ''
      }else if(param.nohinkahi_joho_id === '9'){
        response.kikaku_id='222222'
        response.kikaku_mei='◇◇企画', 
        response.knjjh_id= '222222',     
        response.shoho_moto_iryokikan_name='処方元医療機関名', 
        response.shoho_moto_iryokikan_code='23456'   
        response.shinryoka_mei='診療科2',      
        response.ishi_mei='医師2',    
        response.seihin_mei='製品名',  
        response.toyo_vial_count= '10',    
        response.nohin_ymd= '20250901', 
        response.nohinkahi_joho_id='1',  
        response.toyo_ymd='',
        response.toyo_ymd_flg='0',
        response.shoho_ymd= '',
        response.shoho_ymd_flg= '0',
        response.toyo_cnt= '',
        response.toyo_cnt_flg= '0',     
        response.toyo_amt='',    
        response.shoho_days='10',      
        response.next_toyo_ymd= '20250930',    
        response.next_toyo_ymd_flg= '0',    
        response.tok_ryk_mei_kj= '薬局A',    
        response.tok_ryk_mei_kj_code='1234567'  
        response.mr_rnrk_zku= '',      
        response.biko_1= '',     
        response.biko_2= '',      
        response.biko_3= '',     
        response.biko_4= '',      
        response.biko_5= ''
      }
    }
      
    //リクエストエラー
    else if (stub === '4'){
      response.nb_err_cod='400'
    }
    // 0件
    else if (stub === '5') {
      response.nb_err_cod = '404'
    }
    //システムエラー
    else if (stub === '6') {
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
function decodeRequestParameter(encoded: string): { nohinkahi_joho_id: string } | null {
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

import {
  GetRequest,
  GetResponse,
} from '@/types/getSPStatusPatientIdInputInit'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'
import { ErrorCode } from '@/types/http'

/**
 * 一覧検索 API スタブ
 */
export class GetSPStatusPatientIdInputInitStub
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

    let nb_err_cod='200'
    const stub = getValue('stubSPSaleAchiveSearch_stub')


    // レスポンス定義
    const response: GetResponse = {
      nb_err_cod:nb_err_cod as ErrorCode,
      err_msg: '',
      err_level: '',
      lst_shoki_inf:[],
      nabu_id: ''

    }

    // cookie値によりレスポンスの場合分け
    if(!!!stub||stub==='1'){
      if (param.dpy_bno==='105') {
        response.lst_shoki_inf=[
          {
            tokuisaki_nm: '得意先F',
            tokuisaki_cod: '6666666',
            syohin_nm: '薬剤A',
            syohin_ryo: '点滴100mg',
            hanbai_nm: '10',
            dpy_bno:'105',
            dpy_kno_gb:'123',
            dpy_no: '1234599',
            dpy_lno: '12345',
            uriage_day: '20250701',
            nabu_id:'',
          }
        ];
      }else if (param.dpy_bno === '106') {
        response.nb_err_cod='220'
        response.lst_shoki_inf = [
          {
            tokuisaki_nm: '',
            tokuisaki_cod: '',
            syohin_nm: '',
            syohin_ryo: '',
            hanbai_nm: '',
            dpy_bno:'106',
            dpy_kno_gb:'',
            dpy_no: '',
            dpy_lno: '',
            uriage_day: '',
            nabu_id:'6',
          }
        ];
      }else if(param.dpy_bno === '107'){
        response.nb_err_cod='220'
        response.lst_shoki_inf=[
          {
            tokuisaki_nm: '',
            tokuisaki_cod: '',
            syohin_nm: '',
            syohin_ryo: '',
            hanbai_nm: '',
            dpy_bno:'107',
            dpy_kno_gb:'',
            dpy_no: '',
            dpy_lno: '',
            uriage_day: '',
            nabu_id:'7',
          }
        ]
      }else if(param.dpy_bno === '108'){
        response.nb_err_cod='220'
        response.lst_shoki_inf=[
          {
            tokuisaki_nm: '',
            tokuisaki_cod: '',
            syohin_nm: '',
            syohin_ryo: '',
            hanbai_nm: '',
            dpy_bno:'108',
            dpy_kno_gb:'',
            dpy_no: '',
            dpy_lno: '',
            uriage_day: '',
            nabu_id:'8',
          }
        ]
      }else if(param.dpy_bno === '109'){
        response.nb_err_cod='220'
        response.lst_shoki_inf=[
          {
            tokuisaki_nm: '',
            tokuisaki_cod: '',
            syohin_nm: '',
            syohin_ryo: '',
            hanbai_nm: '',
            dpy_bno:'109',
            dpy_kno_gb:'',
            dpy_no: '',
            dpy_lno: '',
            uriage_day: '',
            nabu_id:'9',
          }
        ]
      }else if(param.dpy_bno === '111'){
        response.lst_shoki_inf=[
          {
            tokuisaki_nm: '得意先F',
            tokuisaki_cod: '6666666',
            syohin_nm: '薬剤A',
            syohin_ryo: '点滴100mg',
            hanbai_nm: '10',
            dpy_bno:'111',
            dpy_kno_gb:'123',
            dpy_no: '1234599',
            dpy_lno: '12345',
            uriage_day: '20250701',
            nabu_id:'',
          }
        ];
      }else if(param.dpy_bno === '222'){
        response.lst_shoki_inf=[
          {
            tokuisaki_nm: '得意先F',
            tokuisaki_cod: '6666666',
            syohin_nm: '薬剤A',
            syohin_ryo: '点滴100mg',
            hanbai_nm: '10',
            dpy_bno:'222',
            dpy_kno_gb:'123',
            dpy_no: '1234599',
            dpy_lno: '12345',
            uriage_day: '20250701',
            nabu_id:'',
          }
        ];
      }
    }
    
    
    // 0件
    else if (stub === '4') {
      response.nb_err_cod = '404'
    }
    //システムエラー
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

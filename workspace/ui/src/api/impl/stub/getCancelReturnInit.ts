import { GetRequest, GetResponse }from '@/types/getReturnCancelInit'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 受注取消・返品初期表示 API スタブ
 */
export class getCancelReturnInitStub 
  implements Http<GetRequest,GetResponse>
{
    /**
     * 【共通】【依頼情報】【販売実績】の取得
     * @param url 
     * @param param 
     */
     async get (url: string, param: GetRequest): Promise<GetResponse> {
      //1000ミリ秒待つ
          await wait(1000)  

      //レスポンス定義
      const response: GetResponse ={
        nb_err_cod: '200',
        err_msg: '',
        err_level: '',
        del_re_inf:[]
        
      }

      const stub = getValue('stubReturnCancel')
      //cookie値によりレスポンスの場合分け
      //納品可否判断情報のみの場合
      if(!!!stub || stub==='1'){
        console.log('param:',param)
        if(param.nohinkahi_id==='3' || param.nohinkahi_id==='4' || param.nohinkahi_id==='5'){
          console.log('nohinkahi_id:',param.nohinkahi_id)
          response.del_re_inf=[
            {
              tok_nm:'薬局A',
              tok_cod:'1234567',
              seihin_nm:'エヴキーザ',
              kikaku_ryo:'点滴345mg',
              kanja_id:'12345',
              shoho_iryo_nm:'医療機関A',
              shinryoka_nm:'○○科',
              ishi_nm:'医師A',
              nohin_day:'20250815',
              shiten_tanto_nm:'△△支店',
              chumon_nm:'100',
              tokuisaki_nm:'',
              tokuisaki_cod:'',
              syohin_nm:'',
              syohin_ryo:'',
              uriage_day:'',
              denpyo_bango:'',
              eigyobu_nm:'',
              shiten_nm:'',
              tanto_nm:'',
              hanbai_nm:'',
              henpin_ryo:'50',
              henpin_status:'1',
              torikeshi_ryo:'0',
              torikeshi_status:'0',
            }
          ]  
        }else if(param.dpy_bno==='105'){
          console.log('dpy_bno:',param.dpy_bno)
          response.del_re_inf=[
            {
              tok_nm:'',
              tok_cod:'',
              seihin_nm:'',
              kikaku_ryo:'',
              kanja_id:'',
              shoho_iryo_nm:'',
              shinryoka_nm:'',
              ishi_nm:'',
              nohin_day:'',
              shiten_tanto_nm:'',
              chumon_nm:'',
              tokuisaki_nm:'得意先略名',
              tokuisaki_cod:'9876543',
              syohin_nm:'エヴキーザ',
              syohin_ryo:'点滴345mg',
              uriage_day:'20250910',
              denpyo_bango:'1234567-123-456',
              eigyobu_nm:'営業部1',
              shiten_nm:'支店1',
              tanto_nm:'担当者1',
              hanbai_nm:'100',
              henpin_ryo:'0',
              henpin_status:'0',
              torikeshi_ryo:'50',
              torikeshi_status:'1',
            }
          ]  
        }else if(param.dpy_bno==='106' || param.dpy_bno==='107' || param.dpy_bno==='108'){
          response.del_re_inf=[
            {
              tok_nm:'薬局A',
              tok_cod:'1234567',
              seihin_nm:'エヴキーザ',
              kikaku_ryo:'点滴345mg',
              kanja_id:'12345',
              shoho_iryo_nm:'医療機関A',
              shinryoka_nm:'○○科',
              ishi_nm:'医師A',
              nohin_day:'20250815',
              shiten_tanto_nm:'△△支店',
              chumon_nm:'100',
              tokuisaki_nm:'',
              tokuisaki_cod:'',
              syohin_nm:'',
              syohin_ryo:'',
              uriage_day:'20250910',
              denpyo_bango:'1234567-123-456',
              eigyobu_nm:'営業部1',
              shiten_nm:'支店1',
              tanto_nm:'担当者1',
              hanbai_nm:'100',
              henpin_ryo:'50',
              henpin_status:'1',
              torikeshi_ryo:'50',
              torikeshi_status:'1',
            }
          ]  
        }
      }else if(stub==='2'){
        response.nb_err_cod = '404'
      }else if(stub === '3'){
        response.nb_err_cod='500'
      }
      
      return response
    }
    /**
       * HTTP Request by post
       * @param url URLの末尾
       * @param param パラメータ
       */
      post(url: string, param: GetRequest): Promise<GetResponse> {
        throw new Error('Method not implemented.')
      }
    
      /**
       * HTTP Request by put
       * @param url URLの末尾
       * @param param パラメータ
       */
      put(url: string, param: GetRequest): Promise<GetResponse> {
        throw new Error('Method not implemented.')
      }
    
      /**
       * HTTP Request by delete
       * @param url URLの末尾
       * @param param パラメータ
       */
      delete(url: string, param: GetRequest): Promise<GetResponse> {
        throw new Error('Method not implemented.')
      }
}
import { GetRequest, GetResponse } from '@/types/getPatientConnectionCandidate'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 患者ID入力(結合先一覧) API
*/
export class ConnectionCandidatesStub implements Http<GetRequest,GetResponse>{
    /**
     * 一覧検索
     * @param url URLの末尾
     * @param param パラメータ
     * @returns APIレスポンス
     */
    async get(url: string,param: GetRequest):Promise<GetResponse>{
        //1000ミリ秒待つ
        await wait(1000)

        //レスポンス定義
        const response: GetResponse ={
            nb_err_cod: '200',
            err_msg:'',
            err_level:'',
            nohin_inf:[]
        }

        // cookie値によりレスポンスの場合分け
        const stub = getValue('getConnectionCandidate')
        if(!!!stub || stub === '1'){
            //未結合が1つ
            if(param.knjjh_id === '1'){
                const inf1 ={
                    /**納品可否判断情報内部ID */
                    uu_id:'1',
                    /**処方元医療機関名 */
                    kikan_nm:'処方元医療機関名1',
                    /**診療科名 */
                    shinryo_nm:'内科',
                    /**医師名 */
                    ishi_nm:'高橋',
                    /**注文実数 */
                    chumon_jitsu_suryo:'5',
                    /**販売実数量 */
                    hanbai_jitsu_suryo:'',
                    /**納品予定日（希望納期） */
                    nohin_yotei_day:'20251104',
                    /**SP品販売実績紐づけ済みステータス */
                    himozuke_kekka:'未結合',
                }
                response.nohin_inf.push(inf1)
            }
            //未結合が複数
            else if(param.knjjh_id === '2'){
                const inf2 ={
                    /**納品可否判断情報内部ID */
                    uu_id:'2',
                    /**処方元医療機関名 */
                    kikan_nm:'処方元医療機関名2',
                    /**診療科名 */
                    shinryo_nm:'内科',
                    /**医師名 */
                    ishi_nm:'高橋',
                    /**注文実数 */
                    chumon_jitsu_suryo:'5',
                    /**販売実数量 */
                    hanbai_jitsu_suryo:'',
                    /**納品予定日（希望納期） */
                    nohin_yotei_day:'20251105',
                    /**SP品販売実績紐づけ済みステータス */
                    himozuke_kekka:'未結合',
                }

                const inf3={
                    /**納品可否判断情報内部ID */
                    uu_id:'3',
                    /**処方元医療機関名 */
                    kikan_nm:'処方元医療機関名2',
                    /**診療科名 */
                    shinryo_nm:'内科',
                    /**医師名 */
                    ishi_nm:'高橋',
                    /**注文実数 */
                    chumon_jitsu_suryo:'5',
                    /**販売実数量 */
                    hanbai_jitsu_suryo:'',
                    /**納品予定日（希望納期） */
                    nohin_yotei_day:'20251109',
                    /**SP品販売実績紐づけ済みステータス */
                    himozuke_kekka:'未結合',
                }
                response.nohin_inf.push(inf2)
                response.nohin_inf.push(inf3)
            }
            //未結合がない場合
            else if(param.knjjh_id === '3'){
                const inf4 ={
                    /**納品可否判断情報内部ID */
                    uu_id:'4',
                    /**処方元医療機関名 */
                    kikan_nm:'処方元医療機関名4',
                    /**診療科名 */
                    shinryo_nm:'循環器内科',
                    /**医師名 */
                    ishi_nm:'橋本',
                    /**注文実数 */
                    chumon_jitsu_suryo:'5',
                    /**販売実数量 */
                    hanbai_jitsu_suryo:'2',
                    /**納品予定日（希望納期） */
                    nohin_yotei_day:'20251130',
                    /**SP品販売実績紐づけ済みステータス */
                    himozuke_kekka:'結合済',
                }

                const inf5={
                    /**納品可否判断情報内部ID */
                    uu_id:'5',
                    /**処方元医療機関名 */
                    kikan_nm:'処方元医療機関名4',
                    /**診療科名 */
                    shinryo_nm:'循環器内科',
                    /**医師名 */
                    ishi_nm:'橋本',
                    /**注文実数 */
                    chumon_jitsu_suryo:'5',
                    /**販売実数量 */
                    hanbai_jitsu_suryo:'5',
                    /**納品予定日（希望納期） */
                    nohin_yotei_day:'20251110',
                    /**SP品販売実績紐づけ済みステータス */
                    himozuke_kekka:'結合済',
                }

                const inf6={
                    /**納品可否判断情報内部ID */
                    uu_id:'6',
                    /**処方元医療機関名 */
                    kikan_nm:'処方元医療機関名6',
                    /**診療科名 */
                    shinryo_nm:'内科',
                    /**医師名 */
                    ishi_nm:'斉藤',
                    /**注文実数 */
                    chumon_jitsu_suryo:'5',
                    /**販売実数量 */
                    hanbai_jitsu_suryo:'5',
                    /**納品予定日（希望納期） */
                    nohin_yotei_day:'20251107',
                    /**SP品販売実績紐づけ済みステータス */
                    himozuke_kekka:'結合済',
                }

                const inf7={
                    /**納品可否判断情報内部ID */
                    uu_id:'7',
                    /**処方元医療機関名 */
                    kikan_nm:'処方元医療機関名6',
                    /**診療科名 */
                    shinryo_nm:'内科',
                    /**医師名 */
                    ishi_nm:'斉藤',
                    /**注文実数 */
                    chumon_jitsu_suryo:'5',
                    /**販売実数量 */
                    hanbai_jitsu_suryo:'5',
                    /**納品予定日（希望納期） */
                    nohin_yotei_day:'20251105',
                    /**SP品販売実績紐づけ済みステータス */
                    himozuke_kekka:'結合済',
                }

                const inf8={
                    /**納品可否判断情報内部ID */
                    uu_id:'8',
                    /**処方元医療機関名 */
                    kikan_nm:'処方元医療機関名6',
                    /**診療科名 */
                    shinryo_nm:'内科',
                    /**医師名 */
                    ishi_nm:'斉藤',
                    /**注文実数 */
                    chumon_jitsu_suryo:'5',
                    /**販売実数量 */
                    hanbai_jitsu_suryo:'5',
                    /**納品予定日（希望納期） */
                    nohin_yotei_day:'20251101',
                    /**SP品販売実績紐づけ済みステータス */
                    himozuke_kekka:'結合済',
                }
                response.nohin_inf.push(inf4)
                response.nohin_inf.push(inf5)
                response.nohin_inf.push(inf6)
                response.nohin_inf.push(inf7)
                response.nohin_inf.push(inf8)
            }
        }
        //リクエストエラー
        else if(stub === '4'){
            response.nb_err_cod ='400'
        }
        //レスポンスエラー
        else if(stub === '5'){
            response.nb_err_cod ='404'
        }
        //システムエラー
        else if(stub === '6'){
            response.nb_err_cod ='500'
        }
        //リクエストエラー(患者ID)
        else if(stub === '7'){
            response.nb_err_cod = '4001'
        }
        //リクエストエラー(患者ID・得意先コード)
        else if(stub === '8'){
            response.nb_err_cod='4002'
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
import { PostRequest, PostResponse } from '@/types/registerMedicalCase'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 受注取消・返品登録 API スタブ
 */
export class RegistCancelReturnStub implements Http<PostRequest,PostResponse>{
    get(url: string, param: PostRequest): Promise<PostResponse>{
         throw new Error('Method not implemented.')
    }

    async post(url:string,param:PostRequest):Promise<PostResponse>{
        await wait(1000)

        //レスポンス定義
        const response:PostResponse={
            nb_err_cod:'200',
            err_msg:'',
            err_level:''
        }

        const stub=getValue('cancelReturnStub')

        //正常終了
        if(!stub || stub === '1'){
        }
        //リクエスト内容不正
        else if (stub === '10'){
            response.nb_err_cod='400'
        }
        //レスポンス件数0件
        else if (stub === '11'){
            response.nb_err_cod='404'
        }
        //受注取消不可のデータ
        else if (stub === '12'){
            response.nb_err_cod='4001'
        }
        //受注取消数量が納品可否判断情報の注文数を超えている
        else if (stub ==='13'){
            response.nb_err_cod='4002'
        }
        //受注取消数量が1以上の整数でない
        else if (stub === '14'){
            response.nb_err_cod='4003'
        }
        //返品不可のデータ
        else if (stub === '15'){
            response.nb_err_cod='4004'
        }
        //返品数量SP品販売実績の販売数を超えている
        else if (stub === '16'){
            response.nb_err_cod='4005'
        }
        //返品数量が1以上の整数でない
        else if (stub === '17'){
            response.nb_err_cod='4006'
        }
        //サーバーエラー発生時
        else if (stub === '18'){
            response.nb_err_cod='500'
        }
        //タイムアウト
        else if (stub === '21'){
            response.nb_err_cod='-1'
        }
        //ネットワークエラー
        else if (stub === '22'){
            response.nb_err_cod='-3'
        }

        return response 
    }
    async put(url: string, param: PostRequest): Promise<PostResponse> {
        throw new Error('Method not implemented.')
    }
    
    delete(url: string, param: PostRequest): Promise<PostResponse> {
        throw new Error('Method not implemented.')
    }
}
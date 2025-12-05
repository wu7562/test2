import { PostRequest,PostResponse } from "@/types/prescriptionUpdate"; 
import { Http }from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

export class UpdateSPMedicalCaseStub implements Http<PostRequest,PostResponse>{
    get(url:string,param:PostRequest):Promise<PostResponse>{
        throw new Error('Method not implemented.')
    }

    /**
     * POSTリクエスト呼び出し
     * @param url URLの末尾
     * @param param パラメータ
     * @returns APIレスポンス
     */
    async post(url:string,param:PostRequest):Promise<PostResponse>{
        //1000ミリ秒待つ
        await wait(1000)

        //レスポンス定義
        const response:PostResponse={
            nb_err_cod:'200',
            err_msg:'',
            err_level:''
        }

        //cookie値によりレスポンスの場合分け
        const stub = getValue('updateMedicalCase')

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
        //投与(処方)回数が患者ID単位で過去の[症例情報].[投与回数]のうち
        // 最大数+1を超える回数
        else if (stub === '12'){
            response.nb_err_cod='4002'
        }
        //次回投与(処方)予定日が処方日より以前の日付
        else if (stub ==='13'){
            response.nb_err_cod='4003'
        }
        //サーバーエラー発生時
        else if (stub === '14'){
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

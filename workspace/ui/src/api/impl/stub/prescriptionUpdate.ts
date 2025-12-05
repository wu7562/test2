import { PostRequest, PostResponse } from '@/types/prescriptionUpdate'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 処方元医療機関情報更新 API スタブ
 */
export class PrescriptionUpdateStub
    implements Http<PostRequest, PostResponse> {
    get(url: string, param: PostRequest): Promise<PostResponse> {
        throw new Error('Method not implemented.')
    }

    /**
     * POSTリクエスト呼び出し
     * @param url URLの末尾
     * @param param パラメータ
     * @returns APIレスポンス
     */
    async post(url: string, param: PostRequest): Promise<PostResponse> {
        //1000ミリ秒待つ
        await wait(1000)

        // レスポンス定義
        const response: PostResponse = {
            nb_err_cod: '200',
            err_msg: '',
            err_level: '',
        }

        // cookie値によりレスポンスの場合分け
        const stub = getValue('prescriptionUpdate_stub')
        // 正常終了
        if (!stub || stub === '1') {
        }
        // リクエスト内容不正
        else if (stub === '11') {
            response.nb_err_cod = '400'
        }
        // DBに指定された得意先コードがない
        else if (stub === '12') {
            response.nb_err_cod = '404'
        }
        // サーバーエラー発生時
        else if (stub === '13') {
            response.nb_err_cod = '500'
        }
        // タイムアウト
        else if (stub === '21') {
            response.nb_err_cod = '-1'
        }
        // ネットワークエラー
        else if (stub === '22') {
            response.nb_err_cod = '-3'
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

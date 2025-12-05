import { GetRequest, GetResponse } from '@/types/getSex'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 性別リスト取得 API スタブ
 * ISO 5218 準拠:
 *   1: 男性
 *   2: 女性
 *   9: 不明
 */
export class GetSexStub implements Http<GetRequest, GetResponse> {
    /**
     * 性別リスト取得
     * @param url URLの末尾
     * @param param パラメータ
     * @returns APIレスポンス
     */
    async get(url: string, param: GetRequest): Promise<GetResponse> {
        // 1000ミリ秒待つ
        await wait(1000)

        // レスポンス定義
        const response: GetResponse = {
            nb_err_cod: '200',
            err_msg: '',
            err_level: '',
            lst_sex_inf: [],
        }

        // cookie値によりレスポンスを切り替え
        const stub = getValue('getSex_stub')

        // 正常パターン
        if (!!!stub || stub === '1') {
            response.lst_sex_inf = [
                {
                    sex_cod: '0',
                    kanja_sex: '不明',
                },
                {
                    sex_cod: '1',
                    kanja_sex: '男性',
                },
                {
                    sex_cod: '2',
                    kanja_sex: '女性',
                },
                {
                    sex_cod: '9',
                    kanja_sex: '適用不能',
                },
            ]
        }
        // 0件
        else if (stub === '4') {
            response.nb_err_cod = '404'
        }
        // サーバーエラー発生時
        else if (stub === '5') {
            response.nb_err_cod = '500'
        }
        // リクエスト内容の不正
        else if (stub === '11') {
            response.nb_err_cod = '400'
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

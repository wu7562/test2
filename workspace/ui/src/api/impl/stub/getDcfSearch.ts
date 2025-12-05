import { GetRequest, GetResponse } from '@/types/getDcfSearch'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 処方元医療機関検索 API スタブ
 */
export class GetDcfSearchStub implements Http<GetRequest, GetResponse> {
    /**
     * 処方元医療機関検索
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
            all_su: 0,
            sta_row: 0,
            end_row: 0,
            lst_pre_inf: [],
        }

        // cookie値によりレスポンスの場合分け
        const stub = getValue('dcfSearch_stub')
        // 処方元医療機関情報入力画面からの検索
        if (stub === '1') {
            response.lst_pre_inf = [
                {
                    pre_nm: '○○病院',
                    pre_adr: '千代田区大手町',
                    pre_tel_no: '123-4567',
                    pre_dcf_cod: 'AAAAAAA',
                    pre_ryk_nm: '○○クリニック',
                },
            ]
            response.all_su = 1000
        }
        // 処方元医療機関検索画面からの検索
        if (stub === '2') {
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
        } else {
            response.lst_pre_inf = [
                {
                    pre_nm: '○○病院',
                    pre_adr: '千代田区大手町',
                    pre_tel_no: '123-4567',
                    pre_dcf_cod: 'AAAAAAA',
                    pre_ryk_nm: '○○クリニック',
                },
            ]
            response.all_su = 1000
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

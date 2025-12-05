import { PostRequest, PostResponse } from '@/types/updatePatient'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * 施設情報更新 API スタブ
 */
export class UpdatePatientStub implements Http<PostRequest, PostResponse> {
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
    console.log('【UpdatePatientStubが受信したリクエストパラメータ】', JSON.stringify(param, null, 2))

    // レスポンス定義
    const response: PostResponse = {
      nb_err_cod: '200',
      err_msg: '',
      err_level: '',
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('patientUpdate_stub')
    // 正常終了
    if (!stub || stub === '1') {
    }
    // リクエスト内容不正
    else if (stub === '11') {
      response.nb_err_cod = '400'
      response.err_msg = 'リクエスト内容不正'
    }
    // レスポンス件数0件など
    else if (stub === '12') {
      response.nb_err_cod = '404'
      response.err_msg = 'レスポンス件数0件など'
    }
    // サーバーエラー発生時
    else if (stub === '13') {
      response.nb_err_cod = '500'
      response.err_msg = 'サーバーエラーが発生しました'
    }
    //リクエストエラー(企画IDが有効期限外)
    else if( stub === '14'){
      response.nb_err_cod='4043'
      response.err_msg='企画IDが有効期限外'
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

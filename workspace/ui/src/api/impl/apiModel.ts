import { ErrorCode, RequestBase, ResponseBase } from '@/types/http'
import { ApiModel } from '../interface/apiModel'
import { Http } from '../interface/http'
import { HttpHelper } from './httpHelper'
import { Mode } from '../../assets/config.json'
import { redirectError, redirectLogin } from '@/util/redirects'
import * as Paths from '@/router/paths'
import {
  moveURL_Honbu,
  moveURL_List,
  moveURL_Input,
  msUserUrl,
  hnbUserUrl,
} from '@/util/constant'
import { getMoveURL } from '@/util/cookies'
import { Axios } from 'axios'
import { AxiosResponse } from 'axios';

/**
 * API Model ベース
 */
export class ApiModelBase<T extends RequestBase, U extends ResponseBase>
  implements ApiModel<T, U> {
  /**
   * リクエスト用 エンドポイント 接頭辞
   */
  prefixUrl: () => string = () => {
    return ''
  }

  /**
   * GET リクエスト用 エンドポイント
   */
  getUrl: string = ''

  /**
   * POST リクエスト用 エンドポイント
   */
  postUrl: string = ''

  /**
   * PUT リクエスト用 エンドポイント
   */
  putUrl: string = ''

  /**
   * DELETE リクエスト用 エンドポイント
   */
  deleteUrl: string = ''

  /**
   * API通信ヘルパ
   */
  helper: Http<T, U>

  /**
   * コンストラクタ
   */
  constructor() {
    this.helper = this.create()
  }

  /**
   * GETリクエスト呼び出し
   * @param param パラメータ
   * @returns APIレスポンス
   */
  async get(param?: T): Promise<U> {
    // GET
    const res = await this.helper.get(this.getUrl, param)
    // エラー処理
    this.judgeErrorCode(res)
    return res
  }

  /**
   * CSVファイル取得用GETリクエスト
   * @param param パラメータ
   * @returns APIレスポンス
   */
  async getFile(param?: T): Promise<AxiosResponse<U>> {
    //GET
    const res = await this.helper.getFile!(this.getUrl, param)
    //エラー処理
    this.judgeErrorCode(res.data)
    return res
  }
  /**
   * POSTリクエスト呼び出し
   * @param param パラメータ
   * @returns APIレスポンス
   */
  async post(param: T): Promise<U> {
    // POST
    const res = await this.helper.post(this.postUrl, param)
    // エラー処理
    this.judgeErrorCode(res)
    return res
  }

  /**
   * PUTリクエスト呼び出し
   * @param param パラメータ
   * @returns APIレスポンス
   */
  async put(param: T): Promise<U> {
    // PUT
    const res = await this.helper.put(this.putUrl, param)
    // エラー処理
    this.judgeErrorCode(res)
    return res
  }

  /**
   * DELETEリクエスト呼び出し
   * @param param パラメータ
   * @returns APIレスポンス
   */
  async delete(param: T): Promise<U> {
    // DELETE
    const res = await this.helper.delete(this.deleteUrl, param)
    // エラー処理
    this.judgeErrorCode(res)
    return res
  }

  /**
   * エラー判定
   * @param res APIレスポンス
   */
  protected judgeErrorCode<U extends ResponseBase>(res: U): void {
    // 認証切れは即ログイン画面へ飛ばす
    if (this.isGoLoginPage(res.nb_err_cod)) {
      redirectLogin()
      return
    }

    // エラーページに遷移
    if (this.isGoErrorPage(res.nb_err_cod)) {
      redirectError(res.nb_err_cod)
      return // ★追加
    }

    // ★↓ここから追加↓
    // 404エラーは、継承先（個別のAPIクラス）の判定に任せる
    if (this.isGoErrorPageFor404(res.nb_err_cod)) {
      redirectError(res.nb_err_cod)
    }
    // ★↑ここまで追加↑ 
  }

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  protected createStub(): Http<T, U> {
    // スタブは継承先で定義する
    return new HttpHelper()
  }

  /**
   * Httpインスタンス作成
   * @returns Httpインスタンス
   */
  private create(): Http<T, U> {
    if (Mode === 'development') {
      return this.createStub()
    } else {
      return new HttpHelper()
    }
    // return this.createStub()
    //return new HttpHelper()
  }

  /**
   * エラーページに遷移するかどうかを内部エラーコードから判定
   * @param code 内部エラーコード
   * @returns エラーページに遷移するかどうか
   */
  private isGoErrorPage(code: ErrorCode): boolean {
    return code === '500' || code === '401' || code === '403' || code === '440'

  }

  /**
   * ログインページに遷移するかどうかを内部エラーコードから判定
   * @param code 内部エラーコード
   * @returns ログインページに遷移するかどうか
   */
  private isGoLoginPage(code: ErrorCode): boolean {
    return false
  }

  /**
   * ログインページに遷移するかどうかを内部エラーコードから判定
   * @param code 内部エラーコード
   * @returns ログインページに遷移するかどうか
   */
  private isGoRedirectPage(code: ErrorCode): boolean {
    return code === '302'
  }
  // ★↓この関数を丸ごと追加↓
  /**
    * 【個別に上書き用】404エラー時にエラーページに遷移するかどうか
    * @param code 内部エラーコード
    * @returns エラーページに遷移するかどうか
    */
  protected isGoErrorPageFor404(code: ErrorCode): boolean {
    // 共通ルールでは何もしない (false)
    return false
  }
} // ← クラスの閉じカッコ

import router from '@/router'
import { ErrorCode, RequestBase, ResponseBase } from '@/types/http'
import axios from 'axios'
import { Http } from '../interface/http'
import { getAuth, getXsrfToken } from '@/util/cookies'
import { setParams } from '@/util/errCodeParam'
import * as Names from '@/router/names'
import { AxiosResponse } from 'axios';

/** 認証情報 */
const AUTHORIZATION = 'Authorization'
/** CSRF対策トークン */
const X_XSRF_TOKEN = 'X-XSRF-TOKEN'

/**
 * ベースURL
 */
const baseURL: string = ''

/**
 * タイムアウト時間
 */
const timeout: number = 120000

/**
 * axios初期化
 */
const axiosClient = axios.create({
  baseURL: baseURL,
  timeout: timeout,
  headers: {
    'Content-Type': 'application/json;charset=UTF-8',
    'Access-Control-Allow-Origin': '*',
  },
  withCredentials: true,
})

axiosClient.interceptors.request.use(
  (config) => {
    if (config.data !== 'undefined') {
      config.data = JSON.stringify(config.data)
    }

    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

/** 認証確認しないAPIパス */
const NO_AUTH_API_ARRAY = [
  '/auth/login',
  '/auth/syn_login',
  '/login_message',
  '/users/change_password',
]

/**　エラーレスポンス */
const errorRes: ResponseBase = {
  nb_err_cod: '401',
  err_msg: '',
  err_level: '',
}

/**
 * API通信ヘルパ
 */
export class HttpHelper<T extends RequestBase, U extends ResponseBase>
  implements Http<T, U> {
  /**
   * HTTP Request by get
   * @param url URLの末尾
   * @param param パラメータ
   * @returns apiからの返り値
   */
  async get(url: string, param?: T): Promise<U> {
    // 認証チェック
    const err = this.checkToken(url)
    if (err) {
      return err
    }
    try {
      // 未設定の項目は除外する
      const reqParam = this.createNoEmptyParam(param)
      // GET
      return (await axiosClient.get<U>(url, { params: reqParam })).data
    } catch (error: unknown) {
      return this.catchError(error)
    }
  }

  async getFile(url: string, param?: T): Promise<AxiosResponse<U>> {
    // 認証チェック
    const err = this.checkToken(url)
    if (err) {
      // return err
      throw new Error('認証エラー')
    }
    try {
      // 未設定の項目は除外する
      const reqParam = this.createNoEmptyParam(param)
      // GET
      return (await axiosClient.get<U>(url, { params: reqParam }))
    } catch (error: unknown) {
      // return this.catchError(error)
      throw error
    }
  }

  /**
   * HTTP Request by post
   * @param url URLの末尾
   * @param param パラメータ
   * @returns apiからの返り値
   */
  async post(url: string, param: T): Promise<U> {
    // 認証チェック
    const err = this.checkToken(url)
    if (err) {
      return err
    }
    try {
      // 未設定の項目は除外する
      const reqParam = this.createNoEmptyParam(param)
      // POST
      return (await axiosClient.post<U>(url, reqParam)).data
    } catch (error: unknown) {
      return this.catchError(error)
    }
  }

  /**
   * HTTP Request by put
   * @param url URLの末尾
   * @param param パラメータ
   * @returns apiからの返り値
   */
  async put(url: string, param: T): Promise<U> {
    // 認証チェック
    const err = this.checkToken(url)
    if (err) {
      return err
    }
    try {
      // 未設定の項目は除外する
      const reqParam = this.createNoEmptyParam(param)
      // PUT
      return (await axiosClient.put<U>(url, reqParam)).data
    } catch (error: unknown) {
      return this.catchError(error)
    }
  }

  /**
   * HTTP Request by delete
   * @param url URLの末尾
   * @param param パラメータ
   * @returns apiからの返り値
   */
  async delete(url: string, param: T): Promise<U> {
    // 認証チェック
    const err = this.checkToken(url)
    if (err) {
      return err
    }
    try {
      // 未設定の項目は除外する
      const reqParam = this.createNoEmptyParam(param)
      // DELETE
      return (await axiosClient.delete<U>(url, { params: reqParam })).data
    } catch (error: unknown) {
      return this.catchError(error)
    }
  }

  /**
   * エラー処理
   * @param error エラー内容
   * @returns エラー処理情報
   */
  private catchError(error: unknown): Promise<U> {
    // ※Catch 句の変数型の注釈を指定する場合は、'any' または 'unknown' にする必要があるらしい。

    // タイムアウト→'-1'、エラー→'-2'
    const errorRes: ResponseBase = {
      nb_err_cod: '-2' as ErrorCode, // エラーの方が多いためこちらで初期化
      err_msg: '',
      err_level: '',
    }
    // AxiosErrorの場合はステータスによって遷移先を変える
    if (axios.isAxiosError(error)) {
      // タイムアウト
      if (this.isTimeout(error.code)) {
        errorRes.nb_err_cod = '-1' as ErrorCode
        return Promise.resolve(errorRes).then()
      } //ネットワーク
      if (this.isNetwork(error.code)) {
        errorRes.nb_err_cod = '-3' as ErrorCode
        return Promise.resolve(errorRes).then()
      }
      // ステータスが500以上なら'500'をセット
      if (error.response && this.isGoMaintenancePage(error.response.status)) {
        // router.push({ name: Names.MAINTENANCE }) // 削除: 勝手に遷移しない
        errorRes.nb_err_cod = '500' as ErrorCode// 追加: '500' を ApiModelBase に返す
        return Promise.resolve(errorRes).then()
      }
      // 404 などのHTTPステータスコードを 'nb_err_cod' にセットして返す
      if (error.response) {
        // setParams.errCode = error.response.status // 削除
        errorRes.nb_err_cod = String(error.response.status) as ErrorCode// 追加: '404' などをセット
        return Promise.resolve(errorRes).then() // 追加: ApiModelBase に返す
      }
    }
    // 上記以外のエラー (999 の原因)
    // if (setParams.errCode === null || setParams.errCode === '') { // 削除
    //   setParams.errCode = '999' // 削除
    // }
    // router.push({ name: Names.ERROR }) // 削除: 勝手に遷移しない
    errorRes.nb_err_cod = '999' as ErrorCode// 追加: 最終的に不明なエラーは '999' をセットして返す
    return Promise.resolve(errorRes).then()
  }

  /**
   * タイムアウトかどうか
   * @param code HttpStatusコード
   * @returns タイムアウトかどうか
   */
  private isTimeout(code: string | undefined): boolean {
    return code === 'ECONNABORTED'
  }

  /**
   * ネットワークエラーかどうか
   * @param code HttpStatusコード
   * @returns ネットワークエラーかどうか
   */
  private isNetwork(code: string | undefined): boolean {
    return code === 'ERR_NETWORK'
  }

  /**
   * メンテナンスページに遷移するかどうかをステータスから判定
   * @param status HttpStatus
   * @returns メンテナンスページに遷移するかどうか
   */
  private isGoMaintenancePage(status: number): boolean {
    return 500 <= status
  }

  /**
   * 認証トークンをチェック
   * @param url URL
   * @returns エラー
   */
  private checkToken(url: string): Promise<U> | null {
    // 認証が必要なAPIで認証が通っているか
    if (!NO_AUTH_API_ARRAY.includes(url) && getAuth() == '') {
      return Promise.resolve(errorRes).then()
    } else {
      this.setToken()
      return null
    }
  }

  /**
   * ヘッダに認証トークンを設定
   */
  private setToken(): void {
    axiosClient.defaults.headers[AUTHORIZATION] = 'Bearer ' + getAuth()
    axiosClient.defaults.headers[X_XSRF_TOKEN] = getXsrfToken()
  }

  /**
   * 未設定項目除外パラメータ作成
   * @param パラメータ
   * @returns 未設定項目除外パラメータ
   */
  private createNoEmptyParam(param: T | undefined): Record<string, string> {
    // 未設定の項目は除外しつつ、すべての値を Base64URL 化して送信する
    const reqParam: Record<string, string> = {}
    if (!param) {
      return reqParam
    }
    for (const paramKey in param) {
      const paramValue = param[paramKey]
      if (paramValue === undefined || paramValue === null || paramValue === '') {
        continue
      }
      const encoded = this.encodeParamValue(paramValue)
      if (encoded) {
        reqParam[paramKey] = encoded
      }
    }
    return reqParam
  }

  /**
   * 値の型を判定し Base64URL に変換
   * @param value 変換対象
   * @returns Base64URL 文字列
   */
  private encodeParamValue(value: unknown): string | null {
    if (value === null || value === undefined) {
      return null
    }
    if (typeof value === 'string') {
      return this.toBase64Url(value)
    }
    if (typeof value === 'number' || typeof value === 'boolean') {
      return this.toBase64Url(String(value))
    }
    try {
      const jsonString = JSON.stringify(value)
      return this.toBase64Url(jsonString)
    } catch (_error) {
      return null
    }
  }

  /**
   * 文字列を Base64URL に変換
   * @param input 変換対象文字列
   * @returns Base64URL 文字列
   */
  private toBase64Url(input: string): string {
    const utf8Bytes = new TextEncoder().encode(input)
    let binary = ''
    for (let index = 0; index < utf8Bytes.length; index++) {
      binary += String.fromCharCode(utf8Bytes[index])
    }
    return btoa(binary)
      .replace(/\+/g, '-')
      .replace(/\//g, '_')
      .replace(/=+$/, '')
  }
}

import { PostRequest, PostResponse } from '@/types/login'
import { Http } from '@/api/interface/http'
import {
  getValue,
  setShnkbn,
  setAuth,
  setClbId,
  setCode,
  setIsReadyForProposal,
  setTokNm,
  setSzkIkGmnKbn,
  setCodeName,
  setTeiDayOfWeek,
  setProvisionalRegistration,
  setLoginedUserTokCod,
} from '@/util/cookies'
import { wait } from '@/util/promises'

/**
 * ログイン API スタブ
 */
export class LoginStub implements Http<PostRequest, PostResponse> {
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
      next_url: '',
      ircode: 0,
      detail: 0,
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('login_stub')
    // お得意様　パスワード設定不要
    if (!stub || stub === '1') {
      setShnkbn('0')
      setAuth('test1')
      setClbId('clb1')
      // TODO: vue側で設定するようになったら不要
      setCode('0001001')
      setCodeName('〇〇〇〇ドラッグストア 〇〇支店')
      setTeiDayOfWeek('水')
      setTokNm('得意先名B')
      setIsReadyForProposal('1')
      setLoginedUserTokCod('0001001')
      response.ircode = 0
      response.detail = 1
    }
    // お得意様　パスワード設定必要
    else if (stub === '3') {
      setShnkbn('0')
      setAuth('test3')
      setClbId('clb3')
      // TODO: vue側で設定するようになったら不要
      setCode('0001001')
      setCodeName('〇〇薬局')
      setTeiDayOfWeek('水')
      setTokNm('得意先名B')
      setIsReadyForProposal('1')
      setLoginedUserTokCod('0001001')
      response.ircode = 0
      response.detail = 2
    }
    // お得意様　提案準備期間中ログイン
    else if (stub === '4') {
      setShnkbn('0')
      setAuth('test1')
      setClbId('clb1')
      // TODO: vue側で設定するようになったら不要
      setCode('0001001')
      setCodeName('〇〇薬局')
      setTeiDayOfWeek('水')
      setIsReadyForProposal('0')
      setLoginedUserTokCod('0001001')
      response.ircode = 0
      response.detail = 1
    }
    // お得意様ログイン成功　月初めログイン
    else if (stub === '5') {
      setShnkbn('0')
      setAuth('test2')
      setClbId('clb1')
      // TODO: vue側で設定するようになったら不要
      setCode('0001001')
      setCodeName('〇〇薬局')
      setTeiDayOfWeek('月')
      setSzkIkGmnKbn('1')
      setTokNm('得意先名A')
      setIsReadyForProposal('1')
      setLoginedUserTokCod('0001001')
      response.ircode = 0
      response.detail = 1
    }
    // お得意様　所属医療機関変更ログイン
    else if (stub === '6') {
      setShnkbn('0')
      setAuth('test2')
      setClbId('clb1')
      // TODO: vue側で設定するようになったら不要
      setCode('0001001')
      setCodeName('〇〇薬局')
      setTeiDayOfWeek('火')
      setSzkIkGmnKbn('2')
      setTokNm('得意先名B')
      setIsReadyForProposal('1')
      setLoginedUserTokCod('2201001')
      response.ircode = 0
      response.detail = 1
    }
    // お得意様　chan紐づき無しログイン
    else if (stub === '7') {
      setShnkbn('0')
      setAuth('test2')
      setClbId('clb1')
      // TODO: vue側で設定するようになったら不要
      setCode('')
      setProvisionalRegistration('0')
      setCodeName('〇〇薬局')
      setTeiDayOfWeek('火')
      setSzkIkGmnKbn('2')
      setTokNm('得意先名B')
      setIsReadyForProposal('1')
      setLoginedUserTokCod('')
      response.ircode = 0
      response.detail = 1
    }
    // お得意様　コラボポータル仮登録状態ログイン
    else if (stub === '8') {
      setShnkbn('0')
      setAuth('test2')
      setClbId('clb1')
      // TODO: vue側で設定するようになったら不要
      setCode('')
      setProvisionalRegistration('1')
      setCodeName('〇〇薬局')
      setTeiDayOfWeek('火')
      setSzkIkGmnKbn('2')
      setTokNm('得意先名B')
      setIsReadyForProposal('1')
      setLoginedUserTokCod('')
      response.ircode = 0
      response.detail = 1
    }

    // パスワード不一致
    else if (stub === '11') {
      response.ircode = 8
      response.detail = 1
    }
    // SSO連携リトライ回数が上限数を超えている場合
    else if (stub === '12') {
      response.ircode = 8
      response.detail = 6
    }
    // 上記以外(SSO連携失敗)
    else if (stub === '13') {
      response.ircode = 8
      response.detail = 2
      response.next_url = 'https://www.google.com/'
    }
    // パラメータエラー
    else if (stub === '21') {
      response.nb_err_cod = '400'
    }
    // 業務エラー
    else if (stub === '22') {
      response.nb_err_cod = '404'
    }
    // システムエラー
    else if (stub === '23') {
      response.nb_err_cod = '500'
    }
    // タイムアウト
    else if (stub === '31') {
      response.nb_err_cod = '-1'
    }
    // ネットワークエラー
    else if (stub === '32') {
      response.nb_err_cod = '-3'
    }

    return response
  }

  put(url: string, param: PostRequest): Promise<PostResponse> {
    throw new Error('Method not implemented.')
  }

  delete(url: string, param: PostRequest): Promise<PostResponse> {
    throw new Error('Method not implemented.')
  }
}

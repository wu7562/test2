import { RequestBase, ResponseBase } from '@/types/http'
import { ApiModelBase } from './apiModel'
import { PasswordFirstTimeStub } from './stub/passwordFirstTime'
import { Http } from '../interface/http'

/**
 * 初回パスワード設定 API
 */
export class PasswordFirstTimeImpl extends ApiModelBase<
  RequestBase,
  ResponseBase
> {
  /**
   * 初回パスワード設定  API URL
   */
  override postUrl: string = '/users/set_password'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new PasswordFirstTimeStub()
  }
}

import { RequestBase, ResponseBase } from '@/types/http'
import { ApiModelBase } from './apiModel'
import { Http } from '../interface/http'
import { LoginStub } from './stub/login'

/**
 * ログイン API
 */
export class LoginImpl extends ApiModelBase<RequestBase, ResponseBase> {
  /**
   * ログイン API URL
   */
  override postUrl: string = '/auth/login'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new LoginStub()
  }
}

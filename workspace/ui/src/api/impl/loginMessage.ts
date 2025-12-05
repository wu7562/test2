import { RequestBase, ResponseBase } from '@/types/http'
import { ApiModelBase } from './apiModel'
import { Http } from '../interface/http'
import { LoginMessageStub } from './stub/loginMessage'

/**
 * ログインメッセージ API
 */
export class LoginMessageImpl extends ApiModelBase<RequestBase, ResponseBase> {
  /**
   * ログインメッセージ API URL
   */
  override getUrl: string = '/login_message'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new LoginMessageStub()
  }
}

import { RequestBase, ResponseBase } from '@/types/http'
import { ApiModelBase } from './apiModel'
import { Http } from '../interface/http'
import { PasswordStub } from './stub/password'

/**
 * パスワード API
 */
export class PasswordImpl extends ApiModelBase<RequestBase, ResponseBase> {
  /**
   * パスワード変更 API URL
   */
  override postUrl: string = '/users/change_password'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new PasswordStub()
  }
}

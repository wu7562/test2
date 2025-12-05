import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetInputControlStub } from './stub/getInputControl'

/**
 * 入力可否制御取得 API
 */
export class GetInputControlImpl extends ApiModelBase<
  RequestBase,
  ResponseBase
> {
  /**
   * 入力可否制御取得 API URL
   */
  override getUrl: string = this.prefixUrl() + '/api/input_control'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetInputControlStub()
  }
}

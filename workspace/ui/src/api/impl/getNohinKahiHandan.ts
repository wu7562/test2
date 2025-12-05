import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetNohinKahiHandanStub } from './stub/getNohinKahiHandan'

/**
 * 納品可否判断入力 API
 */
export class GetNohinKahiHandanImpl extends ApiModelBase<
  RequestBase,
  ResponseBase
> {
  /**
   * 納品可否判断入力 API URL
   */
  override getUrl: string = this.prefixUrl() + '/NohinKahiHandan_input'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetNohinKahiHandanStub()
  }
}

import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetSPOrderSearchStub } from './stub/getSPOrderSearch'

/**
 * 一覧検索 API
 */
export class GetSPOrderSearchImpl extends ApiModelBase<
  RequestBase,
  ResponseBase
> {
  /**
   * 一覧検索 API URL
   */
  override getUrl: string = this.prefixUrl() + '/SPOrderList_search'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetSPOrderSearchStub()
  }
}

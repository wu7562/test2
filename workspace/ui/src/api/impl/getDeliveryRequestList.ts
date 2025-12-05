import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetDeliveryRequestListStub } from './stub/getDeliveryRequestList'

/**
 * 一覧検索 API
 */
export class GetDeliveryRequestListImpl extends ApiModelBase<
  RequestBase,
  ResponseBase
> {
  /**
   * 一覧検索 API URL
   */
  override getUrl: string = this.prefixUrl() + '/api/deliveryRequest_search'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetDeliveryRequestListStub()
  }
}

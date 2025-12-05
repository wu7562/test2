import { RequestBase, ResponseBase } from '@/types/http'
import { ApiModelBase } from './apiModel'
import { Http } from '../interface/http'
import { DeleteDeliveryRequestStub } from './stub/deleteDeliveryRequest'

/**
 * 納品可否削除 API
 */
export class DeleteDeliveryRequestImpl extends ApiModelBase<RequestBase, ResponseBase> {
  /**
   * 納品可否削除 API URL
   */
  override postUrl: string = this.prefixUrl() + '/api/deliveryRequest_delete'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new DeleteDeliveryRequestStub()
  }
}

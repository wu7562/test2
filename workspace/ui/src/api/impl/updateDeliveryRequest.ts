import { RequestBase, ResponseBase } from '@/types/http'
import { ApiModelBase } from './apiModel'
import { Http } from '../interface/http'
import { UpdateDeliveryRequestStub } from './stub/updateDeliveryRequest'

/**
 * 納品可否依頼内容修正 API
 */
export class UpdateDeliveryRequestImpl extends ApiModelBase<RequestBase, ResponseBase> {
  /**
   * 納品可否依頼内容修正 API URL
   */
  override postUrl: string = this.prefixUrl() + '/api/deliveryRequest_update'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new UpdateDeliveryRequestStub()
  }
}

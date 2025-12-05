import { RequestBase, ResponseBase } from '@/types/http'
import { ApiModelBase } from './apiModel'
import { Http } from '../interface/http'
import { CreateDeliveryRequestStub } from './stub/createDeliveryRequest'

/**
 * 納品可否依頼入力 API
 */
export class CreateDeliveryRequestImpl extends ApiModelBase<RequestBase, ResponseBase> {
  /**
   * 納品可否依頼入力 API URL
   */
  override postUrl: string = this.prefixUrl() + '/api/deliveryRequest_register'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new CreateDeliveryRequestStub()
  }
}

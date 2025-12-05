import { RequestBase, ResponseBase } from '@/types/http'
import { ApiModelBase } from './apiModel'
import { Http } from '../interface/http'
import { DecideDeliveryRequestStub } from './stub/decideDeliveryRequest'

/**
 * 納品可否判断入力 API
 */
export class DecideDeliveryRequestImpl extends ApiModelBase<RequestBase, ResponseBase> {
  /**
   * 納品可否判断入力 API URL
   */
  override postUrl: string = this.prefixUrl() + '/api/deliveryRequest_decision'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new DecideDeliveryRequestStub()
  }
}

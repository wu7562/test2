import { ErrorCode, RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetDeliveryRequestInitStub } from './stub/getDeliveryRequestInit'

/**
 * 納品可否初期表示 API
 */
export class GetDeliveryRequestInitImpl extends ApiModelBase<
  RequestBase,
  ResponseBase
> {
  /**
   * 納品可否初期表示 API URL
   */
  override getUrl: string = this.prefixUrl() + '/api/deliveryRequest_init'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetDeliveryRequestInitStub()
  }
  /**
  * 404エラー時にエラーページに遷移するよう上書き
  */
  protected override isGoErrorPageFor404(code: ErrorCode): boolean {
    // このAPI（明細画面）では、404の時もエラー画面に遷移する
    return code === '404'
  }
}

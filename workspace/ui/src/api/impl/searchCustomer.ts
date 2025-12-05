import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { SearchCustomerStub } from './stub/searchCustomer'

/**
 * 得意先一覧取得 API
 */
export class SearchCustomerImpl extends ApiModelBase<
  RequestBase,
  ResponseBase
> {
  /**
   * 得意先一覧取得 API URL
   */
  override getUrl: string = '/customerCode'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new SearchCustomerStub()
  }
}

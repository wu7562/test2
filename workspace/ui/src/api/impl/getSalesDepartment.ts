import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetSalesDepartmentStub } from './stub/getSalesDepartment'

/**
 * 営業部リスト取得 API
 */
export class GetSalesDepartmentImpl extends ApiModelBase<
  RequestBase,
  ResponseBase
> {
  /**
   * 営業部リスト取得 API URL
   */
  override getUrl: string = '/api/sales_departments'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetSalesDepartmentStub()
  }
}

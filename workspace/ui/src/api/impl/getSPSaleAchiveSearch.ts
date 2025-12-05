import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetSPSaleAchiveSearchStub } from './stub/getSPSaleAchiveSearch'

/**
 * 一覧検索 API
 */
export class GetSPSaleAchiveSearchImpl extends ApiModelBase<
  RequestBase,
  ResponseBase
> {
  /**
   * 一覧検索 API URL
   */
  override getUrl: string = this.prefixUrl() + '/SPSaleAchiveList_search'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetSPSaleAchiveSearchStub()
  }
}

import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetPatientIdSearchStub } from './stub/getPatientIdSearch'

/**
 * 納品可否明細(納品可否依頼入力)検索 API
 */
export class GetPatientIdSearchImpl extends ApiModelBase<
  RequestBase,
  ResponseBase
> {
  /**
   * 納品可否明細(納品可否依頼入力)検索 API URL
   */
  override getUrl: string = this.prefixUrl() + '/api/nohin_init'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetPatientIdSearchStub()
  }
}

import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetPatientIdSearchChangeStub } from './stub/getPatientIdSearchChange'

/**
 * 納品可否明細(納品可否依頼入力)前回納品表示 API
 */
export class GetPatientIdSearchChangeImpl extends ApiModelBase<
  RequestBase,
  ResponseBase
> {
  /**
   * 納品可否明細(納品可否依頼入力)前回納品表示 API URL
   */
  override getUrl: string = this.prefixUrl() + '/api/nohin_count_search'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetPatientIdSearchChangeStub()
  }
}

import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetPatientListSearchStub } from './stub/getPatientListSearch'

/**
 * 一覧検索 API
 */
export class GetPatientListSearchImpl extends ApiModelBase<
  RequestBase,
  ResponseBase
> {
  /**
   * 患者ID情報一覧検索 API URL
   */
  override getUrl: string = this.prefixUrl() + '/api/patientID_search'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetPatientListSearchStub()
  }
}

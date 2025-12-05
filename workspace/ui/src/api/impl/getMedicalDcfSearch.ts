import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetMedicalDcfSearchStub } from './stub/getMedicalDcfSearch'

/**
 * 医療機関検索 API
 */
export class GetMedicalDcfSearchImpl extends ApiModelBase<RequestBase, ResponseBase> {
  /**
   * 医療機関検索 API URL
   */
  override getUrl: string = this.prefixUrl() + '/api/dcf_search'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetMedicalDcfSearchStub()
  }
}

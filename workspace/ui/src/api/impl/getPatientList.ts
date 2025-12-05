import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetPatientListStub } from './stub/getPatientList'

/**
 * 一覧画面初期表示 API
 */
export class GetPatientListImpl extends ApiModelBase<
  RequestBase,
  ResponseBase
> {
  /**
   * 一覧画面初期表示 API URL
   */
  override getUrl: string = this.prefixUrl() + '/patientList_list'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetPatientListStub()
  }
}

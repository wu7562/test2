import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetPatientListCsvStub } from './stub/getPatientListCsv'

/**
 * 一覧CSV出力 API
 */
export class GetPatientListCsvImpl extends ApiModelBase<
  RequestBase,
  ResponseBase
> {
  /**
   * 一覧CSV出力 API URL
   */
  override getUrl: string = '/prescriptionList_csv'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetPatientListCsvStub()
  }
}

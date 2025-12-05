import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetSPOrderListCsvStub } from './stub/getSPOrderListCsv'

/**
 * 一覧CSV出力 API
 */
export class GetSPOrderListCsvImpl extends ApiModelBase<
  RequestBase,
  ResponseBase
> {
  /**
   * 一覧CSV出力 API URL
   */
  override getUrl: string = '/spMedicalCaseList_csv'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetSPOrderListCsvStub()
  }
}

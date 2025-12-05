import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetDrugStub } from './stub/getDrug'

/**
 * 薬剤名・規格/容量取得 API
 */
export class GetDrugImpl extends ApiModelBase<RequestBase, ResponseBase> {
  /**
   * 薬剤名・規格/容量取得 API URL
   */
  override getUrl: string = '/api/drug_specifications_search'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetDrugStub()
  }
}

import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetCompanyStub } from './stub/getCompany'

/**
 * 会社リスト取得 API
 */
export class GetCompanyImpl extends ApiModelBase<RequestBase, ResponseBase> {
  /**
   * 会社リスト取得 API URL
   */
  override getUrl: string = '/api/companies'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetCompanyStub()
  }
}

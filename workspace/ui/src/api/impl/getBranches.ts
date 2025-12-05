import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetBranchesStub } from './stub/getBranches'

/**
 * 支店リスト取得 API
 */
export class GetBranchesImpl extends ApiModelBase<RequestBase, ResponseBase> {
  /**
   * 支店リスト取得 API URL
   */
  override getUrl: string = this.prefixUrl() + '/api/branches'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetBranchesStub()
  }
}

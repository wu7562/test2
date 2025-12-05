import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetAssigneesStub } from './stub/getAssignees'

/**
 * 得意先担当者リスト取得 API
 */
export class GetAssigneesImpl extends ApiModelBase<RequestBase, ResponseBase> {
  /**
   * 得意先担当者リスト取得 API URL
   */
  override getUrl: string = this.prefixUrl() + '/assignees'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetAssigneesStub()
  }
}

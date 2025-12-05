import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetSexStub } from './stub/getSex'

/**
 * 性別 API
 */
export class GetSexImpl extends ApiModelBase<RequestBase, ResponseBase> {
  /**
   * 性別 API URL
   */
  override getUrl: string = this.prefixUrl() + '/api/sex_search'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetSexStub()
  }
}

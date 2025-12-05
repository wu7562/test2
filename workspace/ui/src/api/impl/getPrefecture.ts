import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetPrefectureStub } from './stub/getPrefecture'

/**
 * 県リスト取得 API
 */
export class GetPrefectureImpl extends ApiModelBase<RequestBase, ResponseBase> {
  /**
   * 県リスト取得 API URL
   */
  override getUrl: string = this.prefixUrl() + '/api/prefecture'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetPrefectureStub()
  }
}

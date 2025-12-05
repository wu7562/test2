import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetStatusListInitStub } from './stub/getStatusListInit'

/**
 * 一覧画面初期表示 API
 */
export class GetStatusListInitImpl extends ApiModelBase<
  RequestBase,
  ResponseBase
> {
  /**
   * 一覧画面初期表示 API URL
   */
  override getUrl: string = this.prefixUrl() + '/api/shoreKanriStatusList_init'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetStatusListInitStub()
  }
}
import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetSectionsStub } from './stub/getSections'

/**
 * 課リスト取得 API
 */
export class GetSectionsImpl extends ApiModelBase<RequestBase, ResponseBase> {
  /**
   * 課リスト取得 API URL
   */
  override getUrl: string = this.prefixUrl() + '/api/sections'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetSectionsStub()
  }
}

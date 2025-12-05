import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetMedicineStub } from './stub/getMedicine'

/**
 * 営業部リスト取得 API
 */
export class GetMedicineImpl extends ApiModelBase<RequestBase, ResponseBase> {
  /**
   * メーカー名リスト取得 API URL
   */
  override getUrl: string = '/medicine'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetMedicineStub()
  }
}

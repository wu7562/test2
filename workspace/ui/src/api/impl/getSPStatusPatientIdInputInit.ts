import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetSPStatusPatientIdInputInitStub } from './stub/getSPStatusPatientIdInputInit'

/**
 * 一覧検索 API
 */
export class GetSPStatusPatientIdInputInitImpl extends ApiModelBase<
  RequestBase,
  ResponseBase
> {
  /**
   * 患者ID入力画面初期表示 API URL
   */
  override getUrl: string =
    this.prefixUrl() + '/api/kanja_inf_init'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetSPStatusPatientIdInputInitStub()
  }
}

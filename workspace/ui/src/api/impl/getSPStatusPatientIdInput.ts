import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetSPStatusPatientIdInputStub } from './stub/getSPStatusPatientIdInput'

/**
 * 一覧検索 API
 */
export class GetSPStatusPatientIdInputImpl extends ApiModelBase<
  RequestBase,
  ResponseBase
> {
  /**
   * 一覧検索 API URL
   */
  override postUrl: string =
    this.prefixUrl() + '/api/shoreKanriStatusList_patientID_register'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new GetSPStatusPatientIdInputStub()
  }
}
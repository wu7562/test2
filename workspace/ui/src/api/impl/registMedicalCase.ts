import { RequestBase, ResponseBase } from '@/types/http'
import { ApiModelBase } from './apiModel'
import { Http } from '../interface/http'
import { RegistMedicalCaseStub } from './stub/registMedicalCase'

/**
 * 症例情報新規登録 API
 */
export class RegistMedicalCaseImpl extends ApiModelBase<RequestBase, ResponseBase> {
  /**
   * 症例情報新規登録 API URL
   */
  override postUrl: string = this.prefixUrl() + '/api/caseInfo_register'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new RegistMedicalCaseStub()
  }
}
import { RequestBase, ResponseBase } from '@/types/http'
import { ApiModelBase } from './apiModel'
import { Http } from '../interface/http'
import { PatientRegistStub } from './stub/registPatient'

/**
 * 患者ID新規登録 API
 */
export class PatientRegistImpl extends ApiModelBase<RequestBase, ResponseBase> {
  /**
   * 患者ID新規登録 API URL
   */
  override postUrl: string = this.prefixUrl() + '/api/patientID_register'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new PatientRegistStub()
  }
}

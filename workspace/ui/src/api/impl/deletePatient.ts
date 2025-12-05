import { RequestBase, ResponseBase } from '@/types/http'
import { ApiModelBase } from './apiModel'
import { Http } from '../interface/http'
import { PatientDeleteStub } from './stub/deletePatient'

/**
 * 患者ID情報削除 API
 */
export class PatientDeleteImpl extends ApiModelBase<RequestBase, ResponseBase> {
  /**
   * 患者ID情報削除 API URL
   */
  override postUrl: string = this.prefixUrl() + '/api/patientID_delete'

  /**
   * Httpインスタンス（スタブ）作成
   * @returns Httpインスタンス（スタブ）
   */
  override createStub(): Http<RequestBase, ResponseBase> {
    return new PatientDeleteStub()
  }
}

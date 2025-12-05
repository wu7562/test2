import { RequestBase, ResponseBase } from '@/types/http'
import { ApiModelBase } from './apiModel'
import { Http } from '../interface/http'
import { PrescriptionUpdateStub } from "./stub/prescriptionUpdate"

/**
 * 処方元医療機関情報更新 API
 */
export class PrescriptionUpdateImpl extends ApiModelBase<
    RequestBase,
    ResponseBase
> {
    /**
     * 処方元医療機関情報更新 API URL
     */
    override postUrl: string = this.prefixUrl() + '/prescription_update'

    /**
     * Httpインスタンス（スタブ）作成
     * @returns Httpインスタンス（スタブ）
     */
    override createStub(): Http<RequestBase, ResponseBase> {
        return new PrescriptionUpdateStub()
    }
}

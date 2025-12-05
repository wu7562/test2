import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from  '../interface/http'
import { ApiModelBase } from './apiModel'
import { UpdateSPMedicalCaseStub } from './stub/updateSPMedicalCase'

/**
 * 症例情報更新　API
 */
export class UpdateSPMedicalCaseImpl extends ApiModelBase<
    RequestBase,
    ResponseBase
>{
    /**
     * 症例情報更新 API URL
     */
    override postUrl: string=this.prefixUrl() + '/api/caseInfo_update'

    /**
     * Httpインスタンス(スタブ)作成
     * @returns Httpインスタンス(スタブ)
     */
    protected override createStub(): Http<RequestBase, ResponseBase> {
        return new UpdateSPMedicalCaseStub()
    }
}
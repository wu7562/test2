import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { ConnectionCandidatesStub } from './stub/getPatientConnectionCandidates'

/**
 * 患者ID入力(結合先一覧) API
 */
export class getConnectionCandidateImpl extends ApiModelBase<
 RequestBase,
 ResponseBase
>{
    /**
     * 患者ID入力(結合先一覧) API
     */
    override getUrl: string='/api/patient_connection_candidates_init'

    /**
     * Httpインスタンス（スタブ）作成
     * @returns Httpインスタンス（スタブ）
     */
    protected override createStub(): Http<RequestBase, ResponseBase> {
        return new ConnectionCandidatesStub()
    }
}
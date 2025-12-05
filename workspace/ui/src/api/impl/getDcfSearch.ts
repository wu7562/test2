import { RequestBase, ResponseBase } from '@/types/http'
import { Http } from '../interface/http'
import { ApiModelBase } from './apiModel'
import { GetDcfSearchStub } from './stub/getDcfSearch'

/**
 * 処方元医療機関検索 API
 */
export class GetDcfSearchImpl extends ApiModelBase<RequestBase, ResponseBase> {
    /**
     * 処方元医療機関検索 API URL
     */
    override getUrl: string = this.prefixUrl() + '/dcf_search'

    /**
     * Httpインスタンス（スタブ）作成
     * @returns Httpインスタンス（スタブ）
     */
    override createStub(): Http<RequestBase, ResponseBase> {
        return new GetDcfSearchStub()
    }
}

import {
  GetRequest,
  GetResponse,
} from '@/types/getSPStatusPatientIdInput'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'
import { ErrorCode } from '@/types/http'

export class GetSPStatusPatientIdInputStub implements Http<GetRequest, GetResponse>
{
  
  async post(url: string, param: GetRequest): Promise<GetResponse> {

    let nb_err_cod='200'

    const response: GetResponse={
      nb_err_cod:nb_err_cod as ErrorCode,
      err_msg:'',
      err_level:'',
    };

    const stub=getValue('stubPatientIdInput')

    //リクエスト内容不正
    if(stub==='400'){
      response.nb_err_cod='400'
    }
    //レスポンス件数0件
    else if(stub === '404'){
      response.nb_err_cod='404'
    }
    //入力された「患者ID」が納品可否判断情報の「納品可」の中に存在しない
    else if(stub === '4001'){
      response.nb_err_cod='4001'
    }
    //入力された「患者ID」と販売実績データの「得意先コード」が
    // 納品可否判断情報の「納品可」の中に存在しない
    else if (stub === '4002'){
      response.nb_err_cod='4002'
    } //システムエラー
    else if (stub === '5') {
      response.nb_err_cod = '500'
    }

    return response
  }
  
  get(url:string, param:GetRequest):Promise<GetResponse>{
    throw new Error('Method not implemented.')
  }
  put(url: string, param: GetRequest): Promise<GetResponse> {
    throw new Error('Method not implemented.')
  }

  delete(url: string, param: GetRequest): Promise<GetResponse> {
    throw new Error('Method not implemented.')
  }
}
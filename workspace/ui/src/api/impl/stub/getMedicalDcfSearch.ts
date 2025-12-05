import {
  GetRequest,
  GetResponse,
} from '@/types/getMedicalDcfSearch'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'

export class GetMedicalDcfSearchStub implements Http<GetRequest, GetResponse> {
  async get(url: string, param: GetRequest): Promise<GetResponse> {
    await wait(1000)

    console.log('【GetMedicalDcfSearchStub 受信】', JSON.stringify(param, null, 2))

    const response: GetResponse = {
      nb_err_cod: '200',
      err_msg: '',
      err_level: '',
      all_su: 0,
      sta_row: 0,
      end_row: 0,
      lst_pre_inf: [],
    }

    const stub = getValue('medicalDcfSearch_stub')

    // ===== エラー分岐 =====
    if (stub === '5') {
      response.nb_err_cod = '500'
      return response
    } else if (stub === '11') {
      response.nb_err_cod = '-1'
      return response
    } else if (stub === '12') {
      response.nb_err_cod = '-3'
      return response
    }

    // ===== 検索条件に応じた分岐 =====

    // (1) 電話番号が入力されている場合 → 1件ヒット
    if (param.pre_tel_no && param.pre_tel_no.length >= 10) {
      const formattedTel = this.formatTel(param.pre_tel_no)
      response.lst_pre_inf = [
        {
          pre_dcf_cod: 'CLN-0001',
          pre_ful_nm: 'さくら病院（正式施設名）',
          pre_adr: '東京都千代田区丸の内1丁目1番地',
          pre_tel_no: formattedTel,
          pre_nm: 'さくら病院',
        },
      ]
      response.all_su = 1
      response.sta_row = 1
      response.end_row = 1
      return response
    }

    // (2) 医療機関名 or 都道府県 が入力されている場合 → 複数件ヒット
    if (param.pre_nm || param.pre_prf_cod) {
      const prefName = this.getPrefName(param.pre_prf_cod)
      response.lst_pre_inf = Array.from({ length: 5 }, (_, i) => ({
        pre_dcf_cod: `CLN-${(i + 1).toString().padStart(4, '0')}`,
        pre_ful_nm: `${param.pre_nm || 'テスト医院'}${i + 1}（正式施設名）`,
        pre_adr: `${prefName}市中央区${i + 1}丁目${i + 2}番地`,
        pre_tel_no: this.formatTel(`0312345${1000 + i}`),
        pre_nm: `${param.pre_nm || 'テスト医院'}${i + 1}`,
      }))
      response.all_su = 5
      response.sta_row = 1
      response.end_row = 5
      return response
    }

    // (3) それ以外（無入力） → 0件（404）
    response.nb_err_cod = '404'
    response.err_msg = '対象データがありませんでした。'
    return response
  }

  /** 電話番号を「AAA-BBBB-残り」形式に整形 */
  private formatTel(tel: string): string {
    if (!tel) return ''
    // 数字以外を削除
    const digits = tel.replace(/\D/g, '')
    if (digits.length <= 3) return digits
    if (digits.length <= 7)
      return `${digits.slice(0, 3)}-${digits.slice(3)}`
    // AAA-BBBB-残り
    return `${digits.slice(0, 3)}-${digits.slice(3, 7)}-${digits.slice(7)}`
  }

  /** 都道府県コード→名前 */
  private getPrefName(code: string | undefined): string {
    switch (code) {
      case '00': return '東京'
      case '01': return '千葉'
      case '02': return '神奈川'
      case '03': return '埼玉'
      default: return '不明'
    }
  }

  async post(): Promise<GetResponse> {
    throw new Error('Method not implemented.')
  }
  put(): Promise<GetResponse> {
    throw new Error('Method not implemented.')
  }
  delete(): Promise<GetResponse> {
    throw new Error('Method not implemented.')
  }
}

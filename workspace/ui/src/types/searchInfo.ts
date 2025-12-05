import { reactive } from "vue";
import { SelectsBase } from "@/types/selects";
import { SearchCustomerItems } from "@/types/searchCustomer";


/**
 * 得意先検索画面　検索状態
 */
export const searchCustomerSearchInfo: searchCustomerParams = reactive({
  sch_flg: false,
  company_options: [],
  selected_company: "",
  egb_options: [],
  selected_department: "",
  bch_options: [],
  selected_branch: "",
  tok_cod: "",
  tok_name: "",
  tel_num: "",
  scroll_pix: 0,
  table_data: [],
  all_su: 0,
  end_row: 0,
});

/**
 * 得意先検索画面 検索状態 データ型
 * @property sch_flg - 検索条件の保存フラグ
 * @property company_options - 会社リスト
 * @property selected_company - 選択会社
 * @property egb_options - 営業部リスト
 * @property selected_department - 選択営業部
 * @property bch_options - 支店リスト
 * @property selected_branch - 選択支店
 * @property tok_cod - 得意先コード
 * @property tok_name - 得意先名
 * @property tel_num - 電話番号
 * @property scroll_pix - スクロール位置
 * @property table_data - 一覧情報テーブル
 * @property all_su - 総件数
 * @property end_row - 終了行
 */
export type searchCustomerParams = {
  sch_flg: boolean;
  company_options: Array<SelectsBase>;
  selected_company: string;
  egb_options: Array<SelectsBase>;
  selected_department: string;
  bch_options: Array<SelectsBase>;
  selected_branch: string;
  tok_cod: string;
  tok_name: string;
  tel_num: string;
  scroll_pix: number;
  table_data: Array<SearchCustomerItems>;
  all_su: number;
  end_row: number;
};
import { GetRequest, GetResponse } from '@/types/getStatusListSearch'
import { Http } from '@/api/interface/http'
import { getValue } from '@/util/cookies'
import { wait } from '@/util/promises'
import { StatusListInfo } from '@/types/getStatusListSearch'
import { nullifyTransforms } from 'vuetify/lib/util/animation.mjs'
/**
 * 一覧検索 API スタブ
 */
export class GetStatusListSearchStub implements Http<GetRequest, GetResponse> {
  /**
   * 一覧検索
   * @param url URLの末尾
   * @param param パラメータ
   * @returns APIレスポンス
   */
  async get(url: string, param: GetRequest): Promise<GetResponse> {
    //1000ミリ秒待つ
    await wait(1000)

    // レスポンス定義
    const response: GetResponse = {
      nb_err_cod: '200',
      err_msg: '',
      err_level: '',
      all_su: 0,
      sta_row: 0,
      end_row: 0,
      status_list: [],
    }

    // cookie値によりレスポンスの場合分け
    const stub = getValue('getStatusListSearch_stub')
    if (!!!stub || stub === '1') {
      //患者ID情報のみ
      const inf =   
       {
        torikeshi_sakujo_kahi: '0',
        knjjh_id:'11111',      
        knjjh_initial:'BB',
        knjjh_sex:'男',
        knjjh_weight:'50',
        knjjh_birthday:'20010102',
        knjjh_iryokikan_mei:'医療機関B',
        /**医療機関DCFコード */
        knjjh_iryokikan_dcf:'12346',
        /**院内識別番号 */
        pt_id_for_hco:'123456789',
        /** 検査名①*/
        kensa_1_mei:'検査1',
        /** 検査名①有無*/
        kensa_1_umu:'あり',
        /** 検査名②*/
        kensa_2_mei:'検査2',
        /** 検査名②有無*/
        kensa_2_umu:'なし',
        /**接種済ワクチン */
        sesshuzumi_wakuchin_mei:'ワクチンB',
        /**接種済ワクチン有無 */
        sesshuzumi_wakuchin_umu:'あり',
        /**治療歴 */
        chiryoreki_mei:'治療',
        /**治療歴有無 */
        chiryoreki_umu:'あり',
        /**投与(処方)開始予定日 */
        toyo_shoho_start_ymd:'20250801',
        /**投与(処方)数 */
        toyo_shoho_su:'10',
        /**投与(処方)量 */
        toyo_shoho_ryo:'20mg',
        /**備考1 */
        biko_1_knjjh:'',
        /**備考2 */
        biko_2_knjjh:'',
        /**備考3 */
        biko_3_knjjh:'',
        /**備考4 */
        biko_4_knjjh:'',
        /**備考5 */
        biko_5_knjjh:'',
        /**得意先CD */
        tok_cod:'',
        /**得意先名 */
        tok_ryk_mei_kj:'',
        /**得意先施設名リンク可否 */
        tok_mei_kahi:'0',
        /**JANコード*/
        jan_cod:'',
        /**製品名 */
        seihin_mei:'',
        /**規格/容量 */
        kikaku_yoryo:'',
        /**数量 */
        toyo_vial_count:'',
        /**伝票部No. */
        dpy_bno:'',
        /**伝票課No.(外部) */
        dpy_kno_gb:'',
        /**伝票No. */
        dpy_no:'',
        /**伝票行No. */
        dpy_lno:'',
        /**伝票年月日 */
        dpy_ymd:'',
        /**売上計上年月日 */
        uriage_ymd:'',
        /**売上数量 */
        uriage_num:'',
        /**患者ID入力ステータス */
        knjjh_id_nyuryoku_status:'なし',
        /**症例入力ステータス */
        spnohin_his_status:'なし',
        /**納品可否入力ステータス */
        nohin_kahi_nyuryoku_status:'',
        /**納品予定日(希望納期) */
        kibo_nohin_ymd:'',
        /**投与(処方)予定日 */
        toyo_yotei_ymd:'',
        /**処方元医療機関DCFコード */
        shoho_moto_dcf_cod:'',
        /**処方元医療機関 */
        shoho_moto_iryokikan_mei:'',
        /**診療科名 */
        shinryoka_mei:'',
        /**医師名 */
        ishi_mei:'',
        /**エンドユーザー施設名 */
        endoyuza_shisetsu_mei:'',
        /**可否判断における補足 */
        kahi_handan_kekka_hosoku:'',
        /**処方回数 */
        shoho_cnt:'',
        /**処方日 */
        shoho_ymd:'',
        /**処方日不明 */
        shoho_ymd_fumei:'',
        /**処方日数 */
        shoho_days:'',
        /**投与日 */
        toyo_ymd:'',
        /**投与日不明 */
        toyo_ymd_fumei:'',
        /**投与(処方)量 */
        toyo_amt:'',
        /**次回処方予定日 */
        next_toyo_ymd:'',
        /**次回処方予定日不明 */
        next_toyo_ymd_fumei:'',
        /**MRへの連絡 */
        mr_rnrk_zku:'',
        /** 症例入力者*/
        his_nyuryoku_sya:'',
        /**患者ID削除日 */
        knjjh_dlt_ymd:'',
        /**納品可否依頼削除日 */
        nohinkahi_joho_dlt_ymd:'',
        /**備考1 */
        biko_1_nohin:'',
        /**備考2 */
        biko_2_nohin:'',
        /**備考3 */
        biko_3_nohin:'',
        /**備考4 */
        biko_4_nohin:'',
        /**備考5 */
        biko_5_nohin:'',
        /**備考1 */
        biko_1_his:'',
        /**備考2 */
        biko_2_his:'',
        /**備考3 */
        biko_3_his:'',
        /**備考4 */
        biko_4_his:'',
        /**備考5 */
        biko_5_his:'',
        /**納品可否判断情報内部ID */
        nohinkahi_joho_id:'',
        /**受注取消/削除リンク */
        ret_del_link:'',
        /**得意先施設名リンク */
        tok_name_link:''
      }
      //納品可否判断(依頼中)
      const inf2= {
        torikeshi_sakujo_kahi: '1',
        knjjh_id:'22222',      
        knjjh_initial:'CC',
        knjjh_sex:'男',
        knjjh_weight:'50',
        knjjh_birthday:'20010103',
        knjjh_iryokikan_mei:'医療機関C',
        /**医療機関DCFコード */
        knjjh_iryokikan_dcf:'12347',
        /**院内識別番号 */
        pt_id_for_hco:'123456789',
        /** 検査名①*/
        kensa_1_mei:'検査1',
        /** 検査名①有無*/
        kensa_1_umu:'なし',
        /** 検査名②*/
        kensa_2_mei:'検査2',
        /** 検査名②有無*/
        kensa_2_umu:'なし',
        /**接種済ワクチン */
        sesshuzumi_wakuchin_mei:'ワクチンB',
        /**接種済ワクチン有無 */
        sesshuzumi_wakuchin_umu:'あり',
        /**治療歴 */
        chiryoreki_mei:'治療',
        /**治療歴有無 */
        chiryoreki_umu:'あり',
        /**投与(処方)開始予定日 */
        toyo_shoho_start_ymd:'20250801',
        /**投与(処方)数 */
        toyo_shoho_su:'10',
        /**投与(処方)量 */
        toyo_shoho_ryo:'20mg',
        /**備考1 */
        biko_1_knjjh:'',
        /**備考2 */
        biko_2_knjjh:'',
        /**備考3 */
        biko_3_knjjh:'',
        /**備考4 */
        biko_4_knjjh:'',
        /**備考5 */
        biko_5_knjjh:'',
        /**得意先CD */
        tok_cod:'1234567',
        /**得意先名 */
        tok_ryk_mei_kj:'得意先C',
        /**得意先施設名リンク可否 */
        tok_mei_kahi:'0',
        /**JANコード*/
        jan_cod:'11111',
        /**製品名 */
        seihin_mei:'製品C',
        /**規格/容量 */
        kikaku_yoryo:'点滴静注液111mg',
        /**数量 */
        toyo_vial_count:'5',
        /**伝票部No. */
        dpy_bno:'',
        /**伝票課No.(外部) */
        dpy_kno_gb:'',
        /**伝票No. */
        dpy_no:'',
        /**伝票行No. */
        dpy_lno:'',
        /**伝票年月日 */
        dpy_ymd:'',
        /**売上計上年月日 */
        uriage_ymd:'',
        /**売上数量 */
        uriage_num:'',
        /**患者ID入力ステータス */
        knjjh_id_nyuryoku_status:'なし',
        /**症例入力ステータス */
        spnohin_his_status:'なし',
        /**納品可否入力ステータス */
        nohin_kahi_nyuryoku_status:'依頼中',
        /**納品予定日(希望納期) */
        kibo_nohin_ymd:'20250930',
        /**投与(処方)予定日 */
        toyo_yotei_ymd:'20251001',
        /**処方元医療機関DCFコード */
        shoho_moto_dcf_cod:'22222',
        /**処方元医療機関 */
        shoho_moto_iryokikan_mei:'処方元医療機関C',
        /**診療科名 */
        shinryoka_mei:'～科',
        /**医師名 */
        ishi_mei:'医師C',
        /**エンドユーザー施設名 */
        endoyuza_shisetsu_mei:'',
        /**可否判断における補足 */
        kahi_handan_kekka_hosoku:'',
        /**処方回数 */
        shoho_cnt:'',
        /**処方日 */
        shoho_ymd:'',
        /**処方日不明 */
        shoho_ymd_fumei:'',
        /**処方日数 */
        shoho_days:'',
        /**投与日 */
        toyo_ymd:'',
        /**投与日不明 */
        toyo_ymd_fumei:'',
        /**投与(処方)量 */
        toyo_amt:'',
        /**次回処方予定日 */
        next_toyo_ymd:'',
        /**次回処方予定日不明 */
        next_toyo_ymd_fumei:'',
        /**MRへの連絡 */
        mr_rnrk_zku:'',
        /** 症例入力者*/
        his_nyuryoku_sya:'',
        /**患者ID削除日 */
        knjjh_dlt_ymd:'',
        /**納品可否依頼削除日 */
        nohinkahi_joho_dlt_ymd:'',
        /**備考1 */
        biko_1_nohin:'',
        /**備考2 */
        biko_2_nohin:'',
        /**備考3 */
        biko_3_nohin:'',
        /**備考4 */
        biko_4_nohin:'',
        /**備考5 */
        biko_5_nohin:'',
        /**備考1 */
        biko_1_his:'',
        /**備考2 */
        biko_2_his:'',
        /**備考3 */
        biko_3_his:'',
        /**備考4 */
        biko_4_his:'',
        /**備考5 */
        biko_5_his:'',
        /**納品可否判断情報内部ID */
        nohinkahi_joho_id:'3',      
        /**受注取消/削除リンク */
        ret_del_link:'',
        /**得意先施設名リンク */
        tok_name_link:''
      }
      //納品可否判断(納品可)
      const inf3={
        torikeshi_sakujo_kahi: '1',
        knjjh_id:'33333',      
        knjjh_initial:'DD',
        knjjh_sex:'女',
        knjjh_weight:'50',
        knjjh_birthday:'20010105',
        knjjh_iryokikan_mei:'医療機関D',
        /**医療機関DCFコード */
        knjjh_iryokikan_dcf:'12349',
        /**院内識別番号 */
        pt_id_for_hco:'123456789',
        /** 検査名①*/
        kensa_1_mei:'検査1',
        /** 検査名①有無*/
        kensa_1_umu:'なし',
        /** 検査名②*/
        kensa_2_mei:'検査2',
        /** 検査名②有無*/
        kensa_2_umu:'なし',
        /**接種済ワクチン */
        sesshuzumi_wakuchin_mei:'ワクチンD',
        /**接種済ワクチン有無 */
        sesshuzumi_wakuchin_umu:'あり',
        /**治療歴 */
        chiryoreki_mei:'治療',
        /**治療歴有無 */
        chiryoreki_umu:'あり',
        /**投与(処方)開始予定日 */
        toyo_shoho_start_ymd:'',
        /**投与(処方)数 */
        toyo_shoho_su:'',
        /**投与(処方)量 */
        toyo_shoho_ryo:'',
        /**備考1 */
        biko_1_knjjh:'',
        /**備考2 */
        biko_2_knjjh:'',
        /**備考3 */
        biko_3_knjjh:'',
        /**備考4 */
        biko_4_knjjh:'',
        /**備考5 */
        biko_5_knjjh:'',
        /**得意先CD */
        tok_cod:'5555555',
        /**得意先名 */
        tok_ryk_mei_kj:'得意先E',
        /**得意先施設名リンク可否 */
        tok_mei_kahi:'0',
        /**JANコード*/
        jan_cod:'11111',
        /**製品名 */
        seihin_mei:'製品E',
        /**規格/容量 */
        kikaku_yoryo:'点滴静注液111mg',
        /**数量 */
        toyo_vial_count:'5',
        /**伝票部No. */
        dpy_bno:'',
        /**伝票課No.(外部) */
        dpy_kno_gb:'',
        /**伝票No. */
        dpy_no:'',
        /**伝票行No. */
        dpy_lno:'',
        /**伝票年月日 */
        dpy_ymd:'',
        /**売上計上年月日 */
        uriage_ymd:'',
        /**売上数量 */
        uriage_num:'',
        /**患者ID入力ステータス */
        knjjh_id_nyuryoku_status:'なし',
        /**症例入力ステータス */
        spnohin_his_status:'なし',
        /**納品可否入力ステータス */
        nohin_kahi_nyuryoku_status:'納品可',
        /**納品予定日(希望納期) */
        kibo_nohin_ymd:'20250930',
        /**投与(処方)予定日 */
        toyo_yotei_ymd:'20251001',
        /**処方元医療機関DCFコード */
        shoho_moto_dcf_cod:'55555',
        /**処方元医療機関 */
        shoho_moto_iryokikan_mei:'処方元医療機関E',
        /**診療科名 */
        shinryoka_mei:'～科',
        /**医師名 */
        ishi_mei:'医師E',
        /**エンドユーザー施設名 */
        endoyuza_shisetsu_mei:'',
        /**可否判断における補足 */
        kahi_handan_kekka_hosoku:'',
        /**処方回数 */
        shoho_cnt:'',
        /**処方日 */
        shoho_ymd:'',
        /**処方日不明 */
        shoho_ymd_fumei:'',
        /**処方日数 */
        shoho_days:'',
        /**投与日 */
        toyo_ymd:'',
        /**投与日不明 */
        toyo_ymd_fumei:'',
        /**投与(処方)量 */
        toyo_amt:'',
        /**次回処方予定日 */
        next_toyo_ymd:'',
        /**次回処方予定日不明 */
        next_toyo_ymd_fumei:'',
        /**MRへの連絡 */
        mr_rnrk_zku:'',
        /** 症例入力者*/
        his_nyuryoku_sya:'',
        /**患者ID削除日 */
        knjjh_dlt_ymd:'',
        /**納品可否依頼削除日 */
        nohinkahi_joho_dlt_ymd:'',
        /**備考1 */
        biko_1_nohin:'',
        /**備考2 */
        biko_2_nohin:'',
        /**備考3 */
        biko_3_nohin:'',
        /**備考4 */
        biko_4_nohin:'',
        /**備考5 */
        biko_5_nohin:'',
        /**備考1 */
        biko_1_his:'',
        /**備考2 */
        biko_2_his:'',
        /**備考3 */
        biko_3_his:'',
        /**備考4 */
        biko_4_his:'',
        /**備考5 */
        biko_5_his:'',
        /**納品可否判断情報内部ID */
        nohinkahi_joho_id:'4',
        /**受注取消/削除リンク */
        ret_del_link:'',
        /**得意先施設名リンク */
        tok_name_link:''
      }
      /**納品可否判断(差し戻し中) */
      const inf4={
        torikeshi_sakujo_kahi: '1',
        knjjh_id:'44444',      
        knjjh_initial:'EE',
        knjjh_sex:'女',
        knjjh_weight:'50',
        knjjh_birthday:'20010105',
        knjjh_iryokikan_mei:'医療機関E',
        /**医療機関DCFコード */
        knjjh_iryokikan_dcf:'12349',
        /**院内識別番号 */
        pt_id_for_hco:'123456789',
        /** 検査名①*/
        kensa_1_mei:'検査1',
        /** 検査名①有無*/
        kensa_1_umu:'なし',
        /** 検査名②*/
        kensa_2_mei:'検査2',
        /** 検査名②有無*/
        kensa_2_umu:'なし',
        /**接種済ワクチン */
        sesshuzumi_wakuchin_mei:'ワクチンD',
        /**接種済ワクチン有無 */
        sesshuzumi_wakuchin_umu:'あり',
        /**治療歴 */
        chiryoreki_mei:'治療',
        /**治療歴有無 */
        chiryoreki_umu:'あり',
        /**投与(処方)開始予定日 */
        toyo_shoho_start_ymd:'',
        /**投与(処方)数 */
        toyo_shoho_su:'',
        /**投与(処方)量 */
        toyo_shoho_ryo:'',
        /**備考1 */
        biko_1_knjjh:'',
        /**備考2 */
        biko_2_knjjh:'',
        /**備考3 */
        biko_3_knjjh:'',
        /**備考4 */
        biko_4_knjjh:'',
        /**備考5 */
        biko_5_knjjh:'',
        /**得意先CD */
        tok_cod:'5555555',
        /**得意先名 */
        tok_ryk_mei_kj:'得意先E',
        /**得意先施設名リンク可否 */
        tok_mei_kahi:'0',
        /**JANコード*/
        jan_cod:'11111',
        /**製品名 */
        seihin_mei:'製品E',
        /**規格/容量 */
        kikaku_yoryo:'点滴静注液111mg',
        /**数量 */
        toyo_vial_count:'5',
        /**伝票部No. */
        dpy_bno:'',
        /**伝票課No.(外部) */
        dpy_kno_gb:'',
        /**伝票No. */
        dpy_no:'',
        /**伝票行No. */
        dpy_lno:'',
        /**伝票年月日 */
        dpy_ymd:'',
        /**売上計上年月日 */
        uriage_ymd:'',
        /**売上数量 */
        uriage_num:'',
        /**患者ID入力ステータス */
        knjjh_id_nyuryoku_status:'なし',
        /**症例入力ステータス */
        spnohin_his_status:'なし',
        /**納品可否入力ステータス */
        nohin_kahi_nyuryoku_status:'差し戻し',
        /**納品予定日(希望納期) */
        kibo_nohin_ymd:'20250930',
        /**投与(処方)予定日 */
        toyo_yotei_ymd:'20251001',
        /**処方元医療機関DCFコード */
        shoho_moto_dcf_cod:'55555',
        /**処方元医療機関 */
        shoho_moto_iryokikan_mei:'処方元医療機関E',
        /**診療科名 */
        shinryoka_mei:'～科',
        /**医師名 */
        ishi_mei:'医師E',
        /**エンドユーザー施設名 */
        endoyuza_shisetsu_mei:'',
        /**可否判断における補足 */
        kahi_handan_kekka_hosoku:'',
        /**処方回数 */
        shoho_cnt:'',
        /**処方日 */
        shoho_ymd:'',
        /**処方日不明 */
        shoho_ymd_fumei:'',
        /**処方日数 */
        shoho_days:'',
        /**投与日 */
        toyo_ymd:'',
        /**投与日不明 */
        toyo_ymd_fumei:'',
        /**投与(処方)量 */
        toyo_amt:'',
        /**次回処方予定日 */
        next_toyo_ymd:'',
        /**次回処方予定日不明 */
        next_toyo_ymd_fumei:'',
        /**MRへの連絡 */
        mr_rnrk_zku:'',
        /** 症例入力者*/
        his_nyuryoku_sya:'',
        /**患者ID削除日 */
        knjjh_dlt_ymd:'',
        /**納品可否依頼削除日 */
        nohinkahi_joho_dlt_ymd:'',
        /**備考1 */
        biko_1_nohin:'',
        /**備考2 */
        biko_2_nohin:'',
        /**備考3 */
        biko_3_nohin:'',
        /**備考4 */
        biko_4_nohin:'',
        /**備考5 */
        biko_5_nohin:'',
        /**備考1 */
        biko_1_his:'',
        /**備考2 */
        biko_2_his:'',
        /**備考3 */
        biko_3_his:'',
        /**備考4 */
        biko_4_his:'',
        /**備考5 */
        biko_5_his:'',
        /**納品可否判断情報内部ID */
        nohinkahi_joho_id:'5',
        /**受注取消/削除リンク */
        ret_del_link:'',
        /**得意先施設名リンク */
        tok_name_link:''
      }
      //**患者ID未入力 */
      const inf5={
        torikeshi_sakujo_kahi: '1',
        knjjh_id:'',      
        knjjh_initial:'',
        knjjh_sex:'',
        knjjh_weight:'',
        knjjh_birthday:'',
        knjjh_iryokikan_mei:'',
        /**医療機関DCFコード */
        knjjh_iryokikan_dcf:'',
        /**院内識別番号 */
        pt_id_for_hco:'',
        /** 検査名①*/
        kensa_1_mei:'',
        /** 検査名①有無*/
        kensa_1_umu:'',
        /** 検査名②*/
        kensa_2_mei:'',
        /** 検査名②有無*/
        kensa_2_umu:'',
        /**接種済ワクチン */
        sesshuzumi_wakuchin_mei:'',
        /**接種済ワクチン有無 */
        sesshuzumi_wakuchin_umu:'',
        /**治療歴 */
        chiryoreki_mei:'',
        /**治療歴有無 */
        chiryoreki_umu:'',
        /**投与(処方)開始予定日 */
        toyo_shoho_start_ymd:'',
        /**投与(処方)数 */
        toyo_shoho_su:'',
        /**投与(処方)量 */
        toyo_shoho_ryo:'',
        /**備考1 */
        biko_1_knjjh:'',
        /**備考2 */
        biko_2_knjjh:'',
        /**備考3 */
        biko_3_knjjh:'',
        /**備考4 */
        biko_4_knjjh:'',
        /**備考5 */
        biko_5_knjjh:'',
        /**得意先CD */
        tok_cod:'6666666',
        /**得意先名 */
        tok_ryk_mei_kj:'得意先F',
        /**得意先施設名リンク可否 */
        tok_mei_kahi:'1',
        /**JANコード*/
        jan_cod:'99999',
        /**製品名 */
        seihin_mei:'製品F',
        /**規格/容量 */
        kikaku_yoryo:'錠剤20mg',
        /**数量 */
        toyo_vial_count:'',
        /**伝票部No. */
        dpy_bno:'105',
        /**伝票課No.(外部) */
        dpy_kno_gb:'123',
        /**伝票No. */
        dpy_no:'1234599',
        /**伝票行No. */
        dpy_lno:'12345',
        /**伝票年月日 */
        dpy_ymd:'20250701',
        /**売上計上年月日 */
        uriage_ymd:'20250701',
        /**売上数量 */
        uriage_num:'3',
        /**患者ID入力ステータス */
        knjjh_id_nyuryoku_status:'なし',
        /**症例入力ステータス */
        spnohin_his_status:'なし',
        /**納品可否入力ステータス */
        nohin_kahi_nyuryoku_status:'',
        /**納品予定日(希望納期) */
        kibo_nohin_ymd:'',
        /**投与(処方)予定日 */
        toyo_yotei_ymd:'',
        /**処方元医療機関DCFコード */
        shoho_moto_dcf_cod:'',
        /**処方元医療機関 */
        shoho_moto_iryokikan_mei:'',
        /**診療科名 */
        shinryoka_mei:'',
        /**医師名 */
        ishi_mei:'',
        /**エンドユーザー施設名 */
        endoyuza_shisetsu_mei:'',
        /**可否判断における補足 */
        kahi_handan_kekka_hosoku:'',
        /**処方回数 */
        shoho_cnt:'',
        /**処方日 */
        shoho_ymd:'',
        /**処方日不明 */
        shoho_ymd_fumei:'',
        /**処方日数 */
        shoho_days:'',
        /**投与日 */
        toyo_ymd:'',
        /**投与日不明 */
        toyo_ymd_fumei:'',
        /**投与(処方)量 */
        toyo_amt:'',
        /**次回処方予定日 */
        next_toyo_ymd:'',
        /**次回処方予定日不明 */
        next_toyo_ymd_fumei:'',
        /**MRへの連絡 */
        mr_rnrk_zku:'',
        /** 症例入力者*/
        his_nyuryoku_sya:'',
        /**患者ID削除日 */
        knjjh_dlt_ymd:'',
        /**納品可否依頼削除日 */
        nohinkahi_joho_dlt_ymd:'',
        /**備考1 */
        biko_1_nohin:'',
        /**備考2 */
        biko_2_nohin:'',
        /**備考3 */
        biko_3_nohin:'',
        /**備考4 */
        biko_4_nohin:'',
        /**備考5 */
        biko_5_nohin:'',
        /**備考1 */
        biko_1_his:'',
        /**備考2 */
        biko_2_his:'',
        /**備考3 */
        biko_3_his:'',
        /**備考4 */
        biko_4_his:'',
        /**備考5 */
        biko_5_his:'',
        /**納品可否判断情報内部ID */
        nohinkahi_joho_id:'',
        /**受注取消/削除リンク */
        ret_del_link:'',
        /**得意先施設名リンク */
        tok_name_link:''
      }
      /**症例未入力&入力可否制御全活性 */
      const inf6={
        torikeshi_sakujo_kahi: '1',
        knjjh_id:'66666',      
        knjjh_initial:'GG',
        knjjh_sex:'男',
        knjjh_weight:'50',
        knjjh_birthday:'20010107',
        knjjh_iryokikan_mei:'医療機関G',
        /**医療機関DCFコード */
        knjjh_iryokikan_dcf:'12345',
        /**院内識別番号 */
        pt_id_for_hco:'123456789',
        /** 検査名①*/
        kensa_1_mei:'検査1',
        /** 検査名①有無*/
        kensa_1_umu:'あり',
        /** 検査名②*/
        kensa_2_mei:'検査2',
        /** 検査名②有無*/
        kensa_2_umu:'なし',
        /**接種済ワクチン */
        sesshuzumi_wakuchin_mei:'ワクチンA',
        /**接種済ワクチン有無 */
        sesshuzumi_wakuchin_umu:'あり',
        /**治療歴 */
        chiryoreki_mei:'治療',
        /**治療歴有無 */
        chiryoreki_umu:'あり',
        /**投与(処方)開始予定日 */
        toyo_shoho_start_ymd:'20250801',
        /**投与(処方)数 */
        toyo_shoho_su:'10',
        /**投与(処方)量 */
        toyo_shoho_ryo:'20mg',
        /**備考1 */
        biko_1_knjjh:'',
        /**備考2 */
        biko_2_knjjh:'',
        /**備考3 */
        biko_3_knjjh:'',
        /**備考4 */
        biko_4_knjjh:'',
        /**備考5 */
        biko_5_knjjh:'',
        /**得意先CD */
        tok_cod:'7777777',
        /**得意先名 */
        tok_ryk_mei_kj:'得意先G',
        /**得意先施設名リンク可否 */
        tok_mei_kahi:'1',
        /**JANコード*/
        jan_cod:'12345',
        /**製品名 */
        seihin_mei:'製品A',
        /**規格/容量 */
        kikaku_yoryo:'錠剤10mg',
        /**数量 */
        toyo_vial_count:'20',
        /**伝票部No. */
        dpy_bno:'106',
        /**伝票課No.(外部) */
        dpy_kno_gb:'345',
        /**伝票No. */
        dpy_no:'1234567',
        /**伝票行No. */
        dpy_lno:'12345',
        /**伝票年月日 */
        dpy_ymd:'20250701',
        /**売上計上年月日 */
        uriage_ymd:'20250701',
        /**売上数量 */
        uriage_num:'20',
        /**患者ID入力ステータス */
        knjjh_id_nyuryoku_status:'あり',
        /**症例入力ステータス */
        spnohin_his_status:'なし',
        /**納品可否入力ステータス */
        nohin_kahi_nyuryoku_status:'納品可',
        /**納品予定日(希望納期) */
        kibo_nohin_ymd:'20250731',
        /**投与(処方)予定日 */
        toyo_yotei_ymd:'20250801',
        /**処方元医療機関DCFコード */
        shoho_moto_dcf_cod:'12345',
        /**処方元医療機関 */
        shoho_moto_iryokikan_mei:'処方元医療機関A',
        /**診療科名 */
        shinryoka_mei:'診療科A',
        /**医師名 */
        ishi_mei:'医師A',
        /**エンドユーザー施設名 */
        endoyuza_shisetsu_mei:'エンドユーザー施設A',
        /**可否判断における補足 */
        kahi_handan_kekka_hosoku:'補足',
        /**処方回数 */
        shoho_cnt:'',
        /**処方日 */
        shoho_ymd:'',
        /**処方日不明 */
        shoho_ymd_fumei:'',
        /**処方日数 */
        shoho_days:'',
        /**投与日 */
        toyo_ymd:'',
        /**投与日不明 */
        toyo_ymd_fumei:'',
        /**投与(処方)量 */
        toyo_amt:'',
        /**次回処方予定日 */
        next_toyo_ymd:'',
        /**次回処方予定日不明 */
        next_toyo_ymd_fumei:'',
        /**MRへの連絡 */
        mr_rnrk_zku:'',
        /** 症例入力者*/
        his_nyuryoku_sya:'',
        /**患者ID削除日 */
        knjjh_dlt_ymd:'',
        /**納品可否依頼削除日 */
        nohinkahi_joho_dlt_ymd:'',
        /**備考1 */
        biko_1_nohin:'',
        /**備考2 */
        biko_2_nohin:'',
        /**備考3 */
        biko_3_nohin:'',
        /**備考4 */
        biko_4_nohin:'',
        /**備考5 */
        biko_5_nohin:'',
        /**備考1 */
        biko_1_his:'',
        /**備考2 */
        biko_2_his:'',
        /**備考3 */
        biko_3_his:'',
        /**備考4 */
        biko_4_his:'',
        /**備考5 */
        biko_5_his:'',
        /**納品可否判断情報内部ID */
        nohinkahi_joho_id:'6',
        /**受注取消/削除リンク */
        ret_del_link:'',
        /**得意先施設名リンク */
        tok_name_link:''
      }
      /**症例入力済み */
      const inf7={
        torikeshi_sakujo_kahi: '1',
        knjjh_id:'77777',      
        knjjh_initial:'GG',
        knjjh_sex:'男',
        knjjh_weight:'50',
        knjjh_birthday:'20010107',
        knjjh_iryokikan_mei:'医療機関G',
        /**医療機関DCFコード */
        knjjh_iryokikan_dcf:'12345',
        /**院内識別番号 */
        pt_id_for_hco:'123456789',
        /** 検査名①*/
        kensa_1_mei:'検査1',
        /** 検査名①有無*/
        kensa_1_umu:'あり',
        /** 検査名②*/
        kensa_2_mei:'検査2',
        /** 検査名②有無*/
        kensa_2_umu:'なし',
        /**接種済ワクチン */
        sesshuzumi_wakuchin_mei:'ワクチンA',
        /**接種済ワクチン有無 */
        sesshuzumi_wakuchin_umu:'あり',
        /**治療歴 */
        chiryoreki_mei:'治療',
        /**治療歴有無 */
        chiryoreki_umu:'あり',
        /**投与(処方)開始予定日 */
        toyo_shoho_start_ymd:'20250801',
        /**投与(処方)数 */
        toyo_shoho_su:'10',
        /**投与(処方)量 */
        toyo_shoho_ryo:'20mg',
        /**備考1 */
        biko_1_knjjh:'',
        /**備考2 */
        biko_2_knjjh:'',
        /**備考3 */
        biko_3_knjjh:'',
        /**備考4 */
        biko_4_knjjh:'',
        /**備考5 */
        biko_5_knjjh:'',
        /**得意先CD */
        tok_cod:'7777777',
        /**得意先名 */
        tok_ryk_mei_kj:'得意先G',
        /**得意先施設名リンク可否 */
        tok_mei_kahi:'1',
        /**JANコード*/
        jan_cod:'12345',
        /**製品名 */
        seihin_mei:'製品A',
        /**規格/容量 */
        kikaku_yoryo:'錠剤10mg',
        /**数量 */
        toyo_vial_count:'20',
        /**伝票部No. */
        dpy_bno:'107',
        /**伝票課No.(外部) */
        dpy_kno_gb:'123',
        /**伝票No. */
        dpy_no:'1234567',
        /**伝票行No. */
        dpy_lno:'12345',
        /**伝票年月日 */
        dpy_ymd:'20250701',
        /**売上計上年月日 */
        uriage_ymd:'20250701',
        /**売上数量 */
        uriage_num:'20',
        /**患者ID入力ステータス */
        knjjh_id_nyuryoku_status:'あり',
        /**症例入力ステータス */
        spnohin_his_status:'あり',
        /**納品可否入力ステータス */
        nohin_kahi_nyuryoku_status:'納品可',
        /**納品予定日(希望納期) */
        kibo_nohin_ymd:'20250731',
        /**投与(処方)予定日 */
        toyo_yotei_ymd:'20250801',
        /**処方元医療機関DCFコード */
        shoho_moto_dcf_cod:'12345',
        /**処方元医療機関 */
        shoho_moto_iryokikan_mei:'処方元医療機関A',
        /**診療科名 */
        shinryoka_mei:'診療科A',
        /**医師名 */
        ishi_mei:'医師A',
        /**エンドユーザー施設名 */
        endoyuza_shisetsu_mei:'エンドユーザー施設A',
        /**可否判断における補足 */
        kahi_handan_kekka_hosoku:'補足',
        /**処方回数 */
        shoho_cnt:'3',
        /**処方日 */
        shoho_ymd:'20250912',
        /**処方日不明 */
        shoho_ymd_fumei:'',
        /**処方日数 */
        shoho_days:'3',
        /**投与日 */
        toyo_ymd:'20250913',
        /**投与日不明 */
        toyo_ymd_fumei:'',
        /**投与(処方)量 */
        toyo_amt:'30mg',
        /**次回処方予定日 */
        next_toyo_ymd:'20250914',
        /**次回処方予定日不明 */
        next_toyo_ymd_fumei:'',
        /**MRへの連絡 */
        mr_rnrk_zku:'',
        /** 症例入力者*/
        his_nyuryoku_sya:'症例入力者',
        /**患者ID削除日 */
        knjjh_dlt_ymd:'',
        /**納品可否依頼削除日 */
        nohinkahi_joho_dlt_ymd:'',
        /**備考1 */
        biko_1_nohin:'',
        /**備考2 */
        biko_2_nohin:'',
        /**備考3 */
        biko_3_nohin:'',
        /**備考4 */
        biko_4_nohin:'',
        /**備考5 */
        biko_5_nohin:'',
        /**備考1 */
        biko_1_his:'',
        /**備考2 */
        biko_2_his:'',
        /**備考3 */
        biko_3_his:'',
        /**備考4 */
        biko_4_his:'',
        /**備考5 */
        biko_5_his:'',
        /**納品可否判断情報内部ID */
        nohinkahi_joho_id:'7',
        /**受注取消/削除リンク */
        ret_del_link:'',
        /**得意先施設名リンク */
        tok_name_link:''
      }
      /**症例未入力&入力可否制御全非活性 */
      const inf8={
        torikeshi_sakujo_kahi: '1',
        knjjh_id:'88888',      
        knjjh_initial:'GG',
        knjjh_sex:'男',
        knjjh_weight:'50',
        knjjh_birthday:'20010107',
        knjjh_iryokikan_mei:'医療機関G',
        /**医療機関DCFコード */
        knjjh_iryokikan_dcf:'12345',
        /**院内識別番号 */
        pt_id_for_hco:'123456789',
        /** 検査名①*/
        kensa_1_mei:'検査1',
        /** 検査名①有無*/
        kensa_1_umu:'あり',
        /** 検査名②*/
        kensa_2_mei:'検査2',
        /** 検査名②有無*/
        kensa_2_umu:'なし',
        /**接種済ワクチン */
        sesshuzumi_wakuchin_mei:'ワクチンA',
        /**接種済ワクチン有無 */
        sesshuzumi_wakuchin_umu:'あり',
        /**治療歴 */
        chiryoreki_mei:'治療',
        /**治療歴有無 */
        chiryoreki_umu:'あり',
        /**投与(処方)開始予定日 */
        toyo_shoho_start_ymd:'20250801',
        /**投与(処方)数 */
        toyo_shoho_su:'10',
        /**投与(処方)量 */
        toyo_shoho_ryo:'20mg',
        /**備考1 */
        biko_1_knjjh:'',
        /**備考2 */
        biko_2_knjjh:'',
        /**備考3 */
        biko_3_knjjh:'',
        /**備考4 */
        biko_4_knjjh:'',
        /**備考5 */
        biko_5_knjjh:'',
        /**得意先CD */
        tok_cod:'8888888',
        /**得意先名 */
        tok_ryk_mei_kj:'得意先G',
        /**得意先施設名リンク可否 */
        tok_mei_kahi:'1',
        /**JANコード*/
        jan_cod:'12345',
        /**製品名 */
        seihin_mei:'製品A',
        /**規格/容量 */
        kikaku_yoryo:'錠剤10mg',
        /**数量 */
        toyo_vial_count:'20',
        /**伝票部No. */
        dpy_bno:'108',
        /**伝票課No.(外部) */
        dpy_kno_gb:'345',
        /**伝票No. */
        dpy_no:'1234567',
        /**伝票行No. */
        dpy_lno:'12345',
        /**伝票年月日 */
        dpy_ymd:'20250701',
        /**売上計上年月日 */
        uriage_ymd:'20250701',
        /**売上数量 */
        uriage_num:'20',
        /**患者ID入力ステータス */
        knjjh_id_nyuryoku_status:'あり',
        /**症例入力ステータス */
        spnohin_his_status:'なし',
        /**納品可否入力ステータス */
        nohin_kahi_nyuryoku_status:'納品可',
        /**納品予定日(希望納期) */
        kibo_nohin_ymd:'20250731',
        /**投与(処方)予定日 */
        toyo_yotei_ymd:'20250801',
        /**処方元医療機関DCFコード */
        shoho_moto_dcf_cod:'12345',
        /**処方元医療機関 */
        shoho_moto_iryokikan_mei:'処方元医療機関A',
        /**診療科名 */
        shinryoka_mei:'診療科A',
        /**医師名 */
        ishi_mei:'医師A',
        /**エンドユーザー施設名 */
        endoyuza_shisetsu_mei:'エンドユーザー施設A',
        /**可否判断における補足 */
        kahi_handan_kekka_hosoku:'補足',
        /**処方回数 */
        shoho_cnt:'',
        /**処方日 */
        shoho_ymd:'',
        /**処方日不明 */
        shoho_ymd_fumei:'',
        /**処方日数 */
        shoho_days:'',
        /**投与日 */
        toyo_ymd:'',
        /**投与日不明 */
        toyo_ymd_fumei:'',
        /**投与(処方)量 */
        toyo_amt:'',
        /**次回処方予定日 */
        next_toyo_ymd:'',
        /**次回処方予定日不明 */
        next_toyo_ymd_fumei:'',
        /**MRへの連絡 */
        mr_rnrk_zku:'',
        /** 症例入力者*/
        his_nyuryoku_sya:'',
        /**患者ID削除日 */
        knjjh_dlt_ymd:'',
        /**納品可否依頼削除日 */
        nohinkahi_joho_dlt_ymd:'',
        /**備考1 */
        biko_1_nohin:'',
        /**備考2 */
        biko_2_nohin:'',
        /**備考3 */
        biko_3_nohin:'',
        /**備考4 */
        biko_4_nohin:'',
        /**備考5 */
        biko_5_nohin:'',
        /**備考1 */
        biko_1_his:'',
        /**備考2 */
        biko_2_his:'',
        /**備考3 */
        biko_3_his:'',
        /**備考4 */
        biko_4_his:'',
        /**備考5 */
        biko_5_his:'',
        /**納品可否判断情報内部ID */
        nohinkahi_joho_id:'8',
        /**受注取消/削除リンク */
        ret_del_link:'',
        /**得意先施設名リンク */
        tok_name_link:''
      }
      /**症例入力済み&全入力項目非活性 */
      const inf9={
        torikeshi_sakujo_kahi: '1',
        knjjh_id:'99999',      
        knjjh_initial:'GG',
        knjjh_sex:'男',
        knjjh_weight:'50',
        knjjh_birthday:'20010107',
        knjjh_iryokikan_mei:'医療機関G',
        /**医療機関DCFコード */
        knjjh_iryokikan_dcf:'12345',
        /**院内識別番号 */
        pt_id_for_hco:'123456789',
        /** 検査名①*/
        kensa_1_mei:'検査1',
        /** 検査名①有無*/
        kensa_1_umu:'あり',
        /** 検査名②*/
        kensa_2_mei:'検査2',
        /** 検査名②有無*/
        kensa_2_umu:'なし',
        /**接種済ワクチン */
        sesshuzumi_wakuchin_mei:'ワクチンA',
        /**接種済ワクチン有無 */
        sesshuzumi_wakuchin_umu:'あり',
        /**治療歴 */
        chiryoreki_mei:'治療',
        /**治療歴有無 */
        chiryoreki_umu:'あり',
        /**投与(処方)開始予定日 */
        toyo_shoho_start_ymd:'20250801',
        /**投与(処方)数 */
        toyo_shoho_su:'10',
        /**投与(処方)量 */
        toyo_shoho_ryo:'20mg',
        /**備考1 */
        biko_1_knjjh:'',
        /**備考2 */
        biko_2_knjjh:'',
        /**備考3 */
        biko_3_knjjh:'',
        /**備考4 */
        biko_4_knjjh:'',
        /**備考5 */
        biko_5_knjjh:'',
        /**得意先CD */
        tok_cod:'7777777',
        /**得意先名 */
        tok_ryk_mei_kj:'得意先H',
        /**得意先施設名リンク可否 */
        tok_mei_kahi:'1',
        /**JANコード*/
        jan_cod:'12345',
        /**製品名 */
        seihin_mei:'製品A',
        /**規格/容量 */
        kikaku_yoryo:'錠剤10mg',
        /**数量 */
        toyo_vial_count:'20',
        /**伝票部No. */
        dpy_bno:'109',
        /**伝票課No.(外部) */
        dpy_kno_gb:'123',
        /**伝票No. */
        dpy_no:'1234567',
        /**伝票行No. */
        dpy_lno:'12345',
        /**伝票年月日 */
        dpy_ymd:'20250701',
        /**売上計上年月日 */
        uriage_ymd:'20250701',
        /**売上数量 */
        uriage_num:'20',
        /**患者ID入力ステータス */
        knjjh_id_nyuryoku_status:'あり',
        /**症例入力ステータス */
        spnohin_his_status:'あり',
        /**納品可否入力ステータス */
        nohin_kahi_nyuryoku_status:'納品可',
        /**納品予定日(希望納期) */
        kibo_nohin_ymd:'20250731',
        /**投与(処方)予定日 */
        toyo_yotei_ymd:'20250801',
        /**処方元医療機関DCFコード */
        shoho_moto_dcf_cod:'12345',
        /**処方元医療機関 */
        shoho_moto_iryokikan_mei:'処方元医療機関A',
        /**診療科名 */
        shinryoka_mei:'診療科A',
        /**医師名 */
        ishi_mei:'医師A',
        /**エンドユーザー施設名 */
        endoyuza_shisetsu_mei:'エンドユーザー施設A',
        /**可否判断における補足 */
        kahi_handan_kekka_hosoku:'補足',
        /**処方回数 */
        shoho_cnt:'3',
        /**処方日 */
        shoho_ymd:'20250912',
        /**処方日不明 */
        shoho_ymd_fumei:'',
        /**処方日数 */
        shoho_days:'3',
        /**投与日 */
        toyo_ymd:'20250913',
        /**投与日不明 */
        toyo_ymd_fumei:'',
        /**投与(処方)量 */
        toyo_amt:'30mg',
        /**次回処方予定日 */
        next_toyo_ymd:'20250914',
        /**次回処方予定日不明 */
        next_toyo_ymd_fumei:'',
        /**MRへの連絡 */
        mr_rnrk_zku:'',
        /** 症例入力者*/
        his_nyuryoku_sya:'症例入力者',
        /**患者ID削除日 */
        knjjh_dlt_ymd:'',
        /**納品可否依頼削除日 */
        nohinkahi_joho_dlt_ymd:'',
        /**備考1 */
        biko_1_nohin:'',
        /**備考2 */
        biko_2_nohin:'',
        /**備考3 */
        biko_3_nohin:'',
        /**備考4 */
        biko_4_nohin:'',
        /**備考5 */
        biko_5_nohin:'',
        /**備考1 */
        biko_1_his:'',
        /**備考2 */
        biko_2_his:'',
        /**備考3 */
        biko_3_his:'',
        /**備考4 */
        biko_4_his:'',
        /**備考5 */
        biko_5_his:'',
        /**納品可否判断情報内部ID */
        nohinkahi_joho_id:'9',
        /**受注取消/削除リンク */
        ret_del_link:'',
        /**得意先施設名リンク */
        tok_name_link:''
      }
      //**患者ID未入力 */
      const inf10={
        torikeshi_sakujo_kahi: '1',
        knjjh_id:'',      
        knjjh_initial:'',
        knjjh_sex:'',
        knjjh_weight:'',
        knjjh_birthday:'',
        knjjh_iryokikan_mei:'',
        /**医療機関DCFコード */
        knjjh_iryokikan_dcf:'',
        /**院内識別番号 */
        pt_id_for_hco:'',
        /** 検査名①*/
        kensa_1_mei:'',
        /** 検査名①有無*/
        kensa_1_umu:'',
        /** 検査名②*/
        kensa_2_mei:'',
        /** 検査名②有無*/
        kensa_2_umu:'',
        /**接種済ワクチン */
        sesshuzumi_wakuchin_mei:'',
        /**接種済ワクチン有無 */
        sesshuzumi_wakuchin_umu:'',
        /**治療歴 */
        chiryoreki_mei:'',
        /**治療歴有無 */
        chiryoreki_umu:'',
        /**投与(処方)開始予定日 */
        toyo_shoho_start_ymd:'',
        /**投与(処方)数 */
        toyo_shoho_su:'',
        /**投与(処方)量 */
        toyo_shoho_ryo:'',
        /**備考1 */
        biko_1_knjjh:'',
        /**備考2 */
        biko_2_knjjh:'',
        /**備考3 */
        biko_3_knjjh:'',
        /**備考4 */
        biko_4_knjjh:'',
        /**備考5 */
        biko_5_knjjh:'',
        /**得意先CD */
        tok_cod:'9999999',
        /**得意先名 */
        tok_ryk_mei_kj:'得意先F',
        /**得意先施設名リンク可否 */
        tok_mei_kahi:'1',
        /**JANコード*/
        jan_cod:'99999',
        /**製品名 */
        seihin_mei:'製品F',
        /**規格/容量 */
        kikaku_yoryo:'錠剤20mg',
        /**数量 */
        toyo_vial_count:'',
        /**伝票部No. */
        dpy_bno:'111',
        /**伝票課No.(外部) */
        dpy_kno_gb:'123',
        /**伝票No. */
        dpy_no:'1234599',
        /**伝票行No. */
        dpy_lno:'12345',
        /**伝票年月日 */
        dpy_ymd:'20250701',
        /**売上計上年月日 */
        uriage_ymd:'20250701',
        /**売上数量 */
        uriage_num:'3',
        /**患者ID入力ステータス */
        knjjh_id_nyuryoku_status:'なし',
        /**症例入力ステータス */
        spnohin_his_status:'なし',
        /**納品可否入力ステータス */
        nohin_kahi_nyuryoku_status:'',
        /**納品予定日(希望納期) */
        kibo_nohin_ymd:'',
        /**投与(処方)予定日 */
        toyo_yotei_ymd:'',
        /**処方元医療機関DCFコード */
        shoho_moto_dcf_cod:'',
        /**処方元医療機関 */
        shoho_moto_iryokikan_mei:'',
        /**診療科名 */
        shinryoka_mei:'',
        /**医師名 */
        ishi_mei:'',
        /**エンドユーザー施設名 */
        endoyuza_shisetsu_mei:'',
        /**可否判断における補足 */
        kahi_handan_kekka_hosoku:'',
        /**処方回数 */
        shoho_cnt:'',
        /**処方日 */
        shoho_ymd:'',
        /**処方日不明 */
        shoho_ymd_fumei:'',
        /**処方日数 */
        shoho_days:'',
        /**投与日 */
        toyo_ymd:'',
        /**投与日不明 */
        toyo_ymd_fumei:'',
        /**投与(処方)量 */
        toyo_amt:'',
        /**次回処方予定日 */
        next_toyo_ymd:'',
        /**次回処方予定日不明 */
        next_toyo_ymd_fumei:'',
        /**MRへの連絡 */
        mr_rnrk_zku:'',
        /** 症例入力者*/
        his_nyuryoku_sya:'',
        /**患者ID削除日 */
        knjjh_dlt_ymd:'',
        /**納品可否依頼削除日 */
        nohinkahi_joho_dlt_ymd:'',
        /**備考1 */
        biko_1_nohin:'',
        /**備考2 */
        biko_2_nohin:'',
        /**備考3 */
        biko_3_nohin:'',
        /**備考4 */
        biko_4_nohin:'',
        /**備考5 */
        biko_5_nohin:'',
        /**備考1 */
        biko_1_his:'',
        /**備考2 */
        biko_2_his:'',
        /**備考3 */
        biko_3_his:'',
        /**備考4 */
        biko_4_his:'',
        /**備考5 */
        biko_5_his:'',
        /**納品可否判断情報内部ID */
        nohinkahi_joho_id:'',
        /**受注取消/削除リンク */
        ret_del_link:'',
        /**得意先施設名リンク */
        tok_name_link:''
      }
      //**患者ID未入力 */
      const inf11={
        torikeshi_sakujo_kahi: '1',
        knjjh_id:'',      
        knjjh_initial:'',
        knjjh_sex:'',
        knjjh_weight:'',
        knjjh_birthday:'',
        knjjh_iryokikan_mei:'',
        /**医療機関DCFコード */
        knjjh_iryokikan_dcf:'',
        /**院内識別番号 */
        pt_id_for_hco:'',
        /** 検査名①*/
        kensa_1_mei:'',
        /** 検査名①有無*/
        kensa_1_umu:'',
        /** 検査名②*/
        kensa_2_mei:'',
        /** 検査名②有無*/
        kensa_2_umu:'',
        /**接種済ワクチン */
        sesshuzumi_wakuchin_mei:'',
        /**接種済ワクチン有無 */
        sesshuzumi_wakuchin_umu:'',
        /**治療歴 */
        chiryoreki_mei:'',
        /**治療歴有無 */
        chiryoreki_umu:'',
        /**投与(処方)開始予定日 */
        toyo_shoho_start_ymd:'',
        /**投与(処方)数 */
        toyo_shoho_su:'',
        /**投与(処方)量 */
        toyo_shoho_ryo:'',
        /**備考1 */
        biko_1_knjjh:'',
        /**備考2 */
        biko_2_knjjh:'',
        /**備考3 */
        biko_3_knjjh:'',
        /**備考4 */
        biko_4_knjjh:'',
        /**備考5 */
        biko_5_knjjh:'',
        /**得意先CD */
        tok_cod:'9876543',
        /**得意先名 */
        tok_ryk_mei_kj:'得意先F',
        /**得意先施設名リンク可否 */
        tok_mei_kahi:'1',
        /**JANコード*/
        jan_cod:'99999',
        /**製品名 */
        seihin_mei:'製品F',
        /**規格/容量 */
        kikaku_yoryo:'錠剤20mg',
        /**数量 */
        toyo_vial_count:'',
        /**伝票部No. */
        dpy_bno:'222',
        /**伝票課No.(外部) */
        dpy_kno_gb:'123',
        /**伝票No. */
        dpy_no:'1234599',
        /**伝票行No. */
        dpy_lno:'12345',
        /**伝票年月日 */
        dpy_ymd:'20250701',
        /**売上計上年月日 */
        uriage_ymd:'20250701',
        /**売上数量 */
        uriage_num:'3',
        /**患者ID入力ステータス */
        knjjh_id_nyuryoku_status:'なし',
        /**症例入力ステータス */
        spnohin_his_status:'なし',
        /**納品可否入力ステータス */
        nohin_kahi_nyuryoku_status:'',
        /**納品予定日(希望納期) */
        kibo_nohin_ymd:'',
        /**投与(処方)予定日 */
        toyo_yotei_ymd:'',
        /**処方元医療機関DCFコード */
        shoho_moto_dcf_cod:'',
        /**処方元医療機関 */
        shoho_moto_iryokikan_mei:'',
        /**診療科名 */
        shinryoka_mei:'',
        /**医師名 */
        ishi_mei:'',
        /**エンドユーザー施設名 */
        endoyuza_shisetsu_mei:'',
        /**可否判断における補足 */
        kahi_handan_kekka_hosoku:'',
        /**処方回数 */
        shoho_cnt:'',
        /**処方日 */
        shoho_ymd:'',
        /**処方日不明 */
        shoho_ymd_fumei:'',
        /**処方日数 */
        shoho_days:'',
        /**投与日 */
        toyo_ymd:'',
        /**投与日不明 */
        toyo_ymd_fumei:'',
        /**投与(処方)量 */
        toyo_amt:'',
        /**次回処方予定日 */
        next_toyo_ymd:'',
        /**次回処方予定日不明 */
        next_toyo_ymd_fumei:'',
        /**MRへの連絡 */
        mr_rnrk_zku:'',
        /** 症例入力者*/
        his_nyuryoku_sya:'',
        /**患者ID削除日 */
        knjjh_dlt_ymd:'',
        /**納品可否依頼削除日 */
        nohinkahi_joho_dlt_ymd:'',
        /**備考1 */
        biko_1_nohin:'',
        /**備考2 */
        biko_2_nohin:'',
        /**備考3 */
        biko_3_nohin:'',
        /**備考4 */
        biko_4_nohin:'',
        /**備考5 */
        biko_5_nohin:'',
        /**備考1 */
        biko_1_his:'',
        /**備考2 */
        biko_2_his:'',
        /**備考3 */
        biko_3_his:'',
        /**備考4 */
        biko_4_his:'',
        /**備考5 */
        biko_5_his:'',
        /**納品可否判断情報内部ID */
        nohinkahi_joho_id:'',
        /**受注取消/削除リンク */
        ret_del_link:'',
        /**得意先施設名リンク */
        tok_name_link:''
      }
      for (let i = 0; i < 10; i++) {
        //  response.status_list.push(inf)
        response.status_list.push(inf2)
        response.status_list.push(inf3)
        response.status_list.push(inf4)
        response.status_list.push(inf5)
        response.status_list.push(inf6)
        response.status_list.push(inf7)
        response.status_list.push(inf8)
        response.status_list.push(inf9)
        response.status_list.push(inf10)
        response.status_list.push(inf11)
      }
      response.all_su = 1000
    }
    // 0件
    else if (stub === '4') {
      response.nb_err_cod = '404'
    }
    //システムエラー
    else if (stub === '5') {
      response.nb_err_cod = '500'
    }
    // タイムアウト
    else if (stub === '11') {
      response.nb_err_cod = '-1'
    }
    // ネットワークエラー
    else if (stub === '12') {
      response.nb_err_cod = '-3'
    }
    return response
  }
    
  async post(url: string, param: GetRequest): Promise<GetResponse> {
    throw new Error('Method not implemented.')
  }

  put(url: string, param: GetRequest): Promise<GetResponse> {
    throw new Error('Method not implemented.')
  }

  delete(url: string, param: GetRequest): Promise<GetResponse> {
    throw new Error('Method not implemented.')
  }
}








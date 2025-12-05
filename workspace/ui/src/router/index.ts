// Composables
import { createRouter, createWebHashHistory } from 'vue-router'
import { setMoveURL, getHonbuFlag, getMoveURL } from '@/util/cookies'
import {
  moveURL_Honbu,
  moveURL_SPOrder,
} from '@/util/constant'
import { redirectHasNotTokcod } from '@/util/redirects'
import * as Names from '@/router/names'
import * as Paths from '@/router/paths'

const routes = [


  // システムエラー画面
  {
    path: Paths.ERROR,
    name: Names.ERROR,
    component: () => import('../page/Error.vue'),
    meta: {
      title: 'ERROR',
      id: '005',
    },
  },





  // 患者ID情報入力
  {
    path: Paths.PatientIdInput,
    name: Names.PatientIdInput,
    component: () => import('../page/PatientIdInput.vue'),
    meta: {
      title: '患者ID情報入力',
    },
  },

  // 患者ID検索一覧
  {
    path: Paths.PatientIdList,
    name: Names.PatientIdList,
    component: () => import('../page/PatientIdList.vue'),
    meta: {
      title: '患者ID情報一覧',
    },
  },

  // 納品可否依頼一覧(依頼入力用/可否判断用)
  {
    path: Paths.DeliveryRequestList,
    name: Names.DeliveryRequestList,
    component: () => import('../page/DeliveryRequestList.vue'),
    meta: {
      title: '納品可否依頼一覧',
    },
  },

  // 納品可否明細(納品可否依頼入力/閲覧/納品可否依頼内容修正)
  {
    path: Paths.DeliveryRequestInput,
    name: Names.DeliveryRequestInput,
    component: () => import('../page/DeliveryRequestInput.vue'),
    meta: {
      title: '納品可否明細(納品可否依頼入力/閲覧/納品可否依頼内容修正)',
    },
  },

  // 納品可否明細(納品可否判断入力)/納品可否判断入力結果
  {
    path: Paths.DeliveryRequestPossibilityInput,
    name: Names.DeliveryRequestPossibilityInput,
    component: () => import('../page/DeliveryRequestPossibilityInput.vue'),
    meta: {
      title: '納品可否明細(納品可否判断入力)/納品可否判断入力結果',
    },
  },

  // SP状況一覧
  {
    path: Paths.SPSaleAchiveList,
    name: Names.SPSaleAchiveList,
    component: () => import('../page/SPSaleAchiveList.vue'),
    meta: {
      title: 'SP状況一覧',
    },
  },

  // 返品・取消
  {
    path: Paths.ReturnCancelInput,
    name: Names.ReturnCancelInput,
    component: () => import('../page/ReturnCancelInput.vue'),
    meta: {
      title: '返品・取消入力',
    },
  },

  // 症例詳細入力
  {
    path: Paths.SPMedicalCaseInput,
    name: Names.SPMedicalCaseInput,
    component: () => import('../page/SPMedicalCaseInput.vue'),
    meta: {
      title: '症例詳細入力',
    },
  },

  // 患者ID入力
  {
    path: Paths.SPStatusPatientIdInput,
    name: Names.SPStatusPatientIdInput,
    component: () => import('../page/SPStatusPatientIdInput.vue'),
    meta: {
      title: '患者ID入力',
    },
  },
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
})

// 認証確認しないページのpath
const noAuthPages = [
  Paths.ERROR,
  Paths.MAINTENANCE,
  Paths.PASSWORD_RESET,
  Paths.APP_LAUNCH,

]

// chanコード変更関連画面のpath
const chanChangePages = [
  Paths.MEMBER_LIST,
  Paths.TOK_REGISTER,
  Paths.TOK_CONFIRM,
  Paths.COLLABO_INDUCED,
]

// 得意先コードを認証しないページのpath
const noTokcodePages = [
  Paths.TOKUISAKI,
  Paths.PASSWORD_CHANGE,
  Paths.TOK_REGISTER,
  Paths.COLLABO_INDUCED,
]
// 社員用ページのpath
const shnPages = [Paths.TOKUISAKI, Paths.PASSWORD_CHANGE]
// 医療機関用ページのpath
const iryouPages = [
  Paths.ORDER_PROPOSAL,
  Paths.NOTICE_CONFIG,
  Paths.TOK_CONFIRM,
  Paths.RESIGN_REQUEST,
]

router.beforeEach((to, from, next) => {
  const mv = getMoveURL()

  // 患者ID一覧へ遷移
  setMoveURL(mv)

  next()
})



export default router

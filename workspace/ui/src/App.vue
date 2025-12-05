<template>
  <v-app>
    <v-main class="content">
      <RouterView />
    </v-main>
    <error-snackbar ref="errorSnackbar" />
    <info-snackbar ref="infoSnackbar" />
  </v-app>
</template>

<script setup lang="ts">
import { onMounted, provide, ref, watch } from 'vue'
import {
  RouteLocationNormalizedLoaded,
  RouterView,
  useRoute,
  useRouter,
} from 'vue-router'
import ErrorSnackbar from './components/view/ErrorSnackbar.vue'
import InfoSnackbar from './components/view/InfoSnackbar.vue'
import { errorSnackbarKey, infoSnackbarKey } from './util/keys'
import { getAuthRole, getHonbuFlag, getMoveURL } from '@/util/cookies'
import {
  judge_honbu_flag,
  moveURL_Error,
  moveURL_OrderInput,
  moveURL_OrderList,
  moveURL_PatientInfo,
  moveURL_SituationList,
} from '@/util/constant'
import {
  DeliveryRequestInput,
  DeliveryRequestList,
  DeliveryRequestPossibilityInput,
  ERROR,
  INDEX_PASS,
  PatientIdInput,
  PatientIdList,
  SPSaleAchiveList,
  SPMedicalCaseInput,
  SPStatusPatientIdInput,
  ReturnCancelInput,
} from '@/router/paths'


/** エラースナックバー定義 */
const errorSnackbar = ref<InstanceType<typeof ErrorSnackbar>>(
  undefined as unknown as InstanceType<typeof ErrorSnackbar>
)
provide(errorSnackbarKey, errorSnackbar)
/** インフォスナックバー定義 */
const infoSnackbar = ref<InstanceType<typeof InfoSnackbar>>(
  undefined as unknown as InstanceType<typeof InfoSnackbar>
)
provide(infoSnackbarKey, infoSnackbar)
/** ルーター */
const route = useRoute()
const router = useRouter()

/**
 * タイトルの設定を行う
 * @param routeInstance
 */
const setTitle = (routeInstance: RouteLocationNormalizedLoaded) => {
  if (routeInstance.meta.title) {
    // タイトルがrouter.jsに設定されている場合。
    document.title = 'SP納品可否サービス/' + routeInstance.meta.title
  } else {
    // タイトルがrouter.jsに設定されていない場合。
    document.title = 'SP納品可否サービス'
  }
}

/**
 * moveURLの正規化
 * @param raw
 * @returns
 */
function normalizeMoveURL(raw?: string | null): string {
  if (!raw) return ''
  let s = raw.trim()
  s = s.replace(/^\/?#\//, '/')
  if (!s.startsWith('/')) s = '/' + s
  return s
}

const ROLE_PRIORITY = [16, 8, 4, 1, 2] as const
type RoleFlag = (typeof ROLE_PRIORITY)[number]

interface RoleConfig {
  defaultPath: string
  allowedPaths: readonly string[]
  moveRouting?: Record<string, string>
}

const roleConfigs: Record<RoleFlag, RoleConfig> = {
  16: {
    defaultPath: PatientIdList,
    allowedPaths: [PatientIdList, PatientIdInput],
    moveRouting: {
      [moveURL_PatientInfo]: PatientIdList,
    },
  },
  8: {
    defaultPath: DeliveryRequestList,
    allowedPaths: [DeliveryRequestList, DeliveryRequestPossibilityInput],
    moveRouting: {
      [moveURL_OrderList]: DeliveryRequestList,
    },
  },
  4: {
    defaultPath: DeliveryRequestInput,
    allowedPaths: [
      DeliveryRequestInput,
      DeliveryRequestList,
      SPSaleAchiveList,
      SPStatusPatientIdInput,
      SPMedicalCaseInput,
      ReturnCancelInput,
    ],
    moveRouting: {
      [moveURL_OrderInput]: DeliveryRequestInput,
      [moveURL_OrderList]: DeliveryRequestList,
      [moveURL_SituationList]: SPSaleAchiveList,
      [moveURL_PatientInfo]: SPStatusPatientIdInput,
    },
  },
  1: {
    defaultPath: SPSaleAchiveList,
    allowedPaths: [
      SPStatusPatientIdInput,
      SPMedicalCaseInput,
      SPSaleAchiveList,
      ReturnCancelInput,
    ],
    moveRouting: {
      [moveURL_SituationList]: SPSaleAchiveList,
    },
  },
  2: {
    defaultPath: SPSaleAchiveList,
    allowedPaths: [SPSaleAchiveList, SPStatusPatientIdInput, SPMedicalCaseInput, ReturnCancelInput],
    moveRouting: {
      [moveURL_SituationList]: SPSaleAchiveList,
      [moveURL_PatientInfo]: SPStatusPatientIdInput,
    },
  },
}

const ALWAYS_ALLOWED_PATHS = [ERROR]

interface AccessDecision {
  targetPath: string
  allowedPaths: Set<string>
}

function extractRoles(roleValue?: number | null): RoleFlag[] {
  const numeric = Number(roleValue ?? 0)
  return ROLE_PRIORITY.filter((flag) => (numeric & flag) === flag)
}

function fallbackPathByMoveUrl(
  moveUrl: string,
  ctx: { roles: RoleFlag[]; honbuFlag?: string | null }
): string | undefined {
  switch (moveUrl) {
    case moveURL_OrderList:
      return DeliveryRequestList
    case moveURL_OrderInput:
      return DeliveryRequestInput
    case moveURL_SituationList: {
      if (ctx.roles.includes(1) || Number(ctx.honbuFlag) === judge_honbu_flag) {
        return SPSaleAchiveList
      }
      return SPSaleAchiveList
    }
    case moveURL_PatientInfo:
      return ctx.roles.includes(16) ? PatientIdList : SPStatusPatientIdInput
    case moveURL_Error:
      return ERROR
    default:
      return undefined
  }
}

function fallbackAllowedPaths(
  moveUrl: string,
  ctx: { honbuFlag?: string | null }
): string[] {
  switch (moveUrl) {
    case moveURL_OrderList:
      return [DeliveryRequestList, DeliveryRequestPossibilityInput]
    case moveURL_OrderInput:
      return [DeliveryRequestInput, DeliveryRequestList]
    case moveURL_SituationList:
      return Number(ctx.honbuFlag) === judge_honbu_flag
        ? [SPStatusPatientIdInput, SPMedicalCaseInput]
        : [SPSaleAchiveList, SPStatusPatientIdInput, SPMedicalCaseInput]
    case moveURL_PatientInfo:
      return [SPStatusPatientIdInput, SPMedicalCaseInput, SPSaleAchiveList]
    default:
      return [INDEX_PASS]
  }
}

// ロールとCookieから初期表示画面と許可ルートを決定
function resolveAccess(): AccessDecision {
  const role = getAuthRole()
  const honbuFlag = getHonbuFlag()
  const moveUrl = normalizeMoveURL(getMoveURL())
  const roles = extractRoles(role)
  const allowedPaths = new Set<string>(ALWAYS_ALLOWED_PATHS)

  roles.forEach((flag) => {
    roleConfigs[flag].allowedPaths.forEach((path) => allowedPaths.add(path))
  })

  if (roles.length === 0 && moveUrl) {
    fallbackAllowedPaths(moveUrl, { honbuFlag }).forEach((path) =>
      allowedPaths.add(path)
    )
  }

  let targetPath = ''

  if (moveUrl) {
    for (const flag of roles) {
      const candidate = roleConfigs[flag].moveRouting?.[moveUrl]
      if (candidate) {
        targetPath = candidate
        break
      }
    }
  }

  if (!targetPath && moveUrl) {
    const fallback = fallbackPathByMoveUrl(moveUrl, { roles, honbuFlag })
    if (fallback) {
      targetPath = fallback
    }
  }

  if (!targetPath) {
    for (const flag of roles) {
      targetPath = roleConfigs[flag].defaultPath
      if (targetPath) break
    }
  }

  if (!targetPath) {
    if (moveUrl) {
      const fallback = fallbackPathByMoveUrl(moveUrl, { roles, honbuFlag })
      if (fallback) {
        targetPath = fallback
      }
    }
  }

  if (!targetPath) {
    targetPath = roles.length === 0 ? (route.path || INDEX_PASS) : ERROR
  }

  allowedPaths.add(targetPath)

  // ユーザーが既に許可されたパス上にいる場合は、そちらを優先して維持する
  if (allowedPaths.has(route.path)) {
    targetPath = route.path
  }

  return { targetPath, allowedPaths }
}

let cachedAccess = resolveAccess()
let initialRedirectApplied = false

onMounted(() => {
  cachedAccess = resolveAccess()
  if (route.path !== cachedAccess.targetPath) {
    initialRedirectApplied = true
    router.replace(cachedAccess.targetPath)
  } else {
    initialRedirectApplied = true
  }
  setTitle(route)
})

watch(
  () => route.path,
  () => {
    setTitle(route)
    cachedAccess = resolveAccess()
    if (!initialRedirectApplied) {
      initialRedirectApplied = true
      if (route.path !== cachedAccess.targetPath) {
        router.replace(cachedAccess.targetPath)
      }
      return
    }
    if (!cachedAccess.allowedPaths.has(route.path) && route.path !== cachedAccess.targetPath) {
      router.replace(cachedAccess.targetPath)
    }
  }
)


</script>

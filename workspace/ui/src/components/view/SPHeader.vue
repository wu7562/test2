<template>
  <v-toolbar class="pl-3 hattyu_header" density="compact">
    <span class="header_ttl">SUZUKEN GROUP　症例情報連携システム : {{ subTitle }}</span>
    <slot name="items"></slot>
    <v-spacer></v-spacer>
    <!-- v-if="isTok() == false && getCode() == ''" -->
    <!-- v-show="menuViewFg" -->
    <span class="header_ttl">{{ kikakuName }}</span>
    <v-app-bar-nav-icon
      @click.stop="drawer = !drawer"
      :icon="mdiDotsHorizontal"
      class="icon_white"
    ></v-app-bar-nav-icon>
  </v-toolbar>
  <v-navigation-drawer
    v-if="menuViewFg"
    v-model="drawer"
    bottom
    temporary
    location="right"
  >
    <v-list class="rounded-0 menu_item">
      <v-list-item
        v-for="(item, index) in items"
        :key="index"
        :href="item.href"
        :class="item.class"
        :value="item"
        @click="item.onClick"
      >
        <div v-if="index === 0">
          <v-list-item-title class="header_menu_close d-flex justify-end">
            <img
              src="@/assets/header_menu_close.png"
              alt=""
              width="20"
              height="26"
          /></v-list-item-title>
        </div>
        <div v-else>
          <v-list-item-title
            v-text="item.title"
            class="header_menu_item"
          ></v-list-item-title>
        </div>
      </v-list-item>
    </v-list>
    <template v-slot:append>
      <div>
        <p class="ver_text">V1.0.0</p>
      </div>
    </template>
  </v-navigation-drawer>
  <v-dialog v-model="confirmAbandonDialog" class="d-flex align-start">
    <v-card class="my-2">
      <v-container>
        <v-row>
          <v-col
            class="d-flex justify-center text-center"
            style="line-height: 1.6"
          >
             <template v-if="logoutAbandonDialog">
                              入力内容が保存されていません。<br />
                              内容を破棄してログアウトしてよろしいですか？
                            </template>
                            <template v-else>
                              入力内容が保存されていません。<br />
                              内容を破棄して画面を遷移してよろしいですか？
                            </template>
          </v-col>
        </v-row>
        <v-row class="d-flex justify-center">
          <v-col cols="auto"
            ><v-btn
              class="text-black nouki_btn_outlined"
              variant="outlined"
              @click="onAbandonCancel"
              >キャンセル</v-btn
            ></v-col
          >
          <v-col cols="auto" class="d-flex justify-end"
            ><c-btn
              class="nouki_btn"
              text="OK"
              :readonly="false"
              @click="onOkClick"
            />
          </v-col>
        </v-row>
      </v-container>
    </v-card>
  </v-dialog>
</template>

<script setup lang="ts">
import { Ref, computed, ref, onMounted, inject, watch } from 'vue'
import { useDisplay } from 'vuetify'
import { platformTrans } from '@/util/platfromTrans'
import { mdiDotsHorizontal } from '@mdi/js'
import {
  setSzkIkGmnKbn,
  setRequestParameterN,
  getAuthRole,
  getAuthLoginTenant,
  type LoginTenant,
} from '@/util/cookies'
import { performLogout } from '@/util/logout'
import * as Paths from '@/router/paths'
import * as Names from '@/router/names'
import {
  registerMode,
  confirmAbandonDialog,
  pendingAction,
  confirmRequired,
} from '@/util/constant'
import router from '@/router'
import type { RouteLocationNormalizedLoaded } from 'vue-router'
import { getSystemSettingsKey } from '@/util/keys'
import { GetSystemSettingsImpl } from '@/api/impl/getSystemSettings'
import { GetResponse } from '@/types/getSystemSettings'
import CBtn from '@/components/control/CBtn.vue'

//API
/** システム設定値取得 */
const apiGetSystemSettings = inject(
  getSystemSettingsKey
) as GetSystemSettingsImpl

/** パスワード変更URL */
const passChangeUrl: Ref<string> = ref<string>('')
/** ログアウトURL */
const logoutUrl: Ref<string> = ref<string>('')
/** 認証ロール */
const authRole = ref<number>(getAuthRole())
/** ログインテナント */
const loginTenant = ref<LoginTenant>(getAuthLoginTenant())
/** ログアウトメニュー種別 */
const logoutMenuKey = computed<MenuKey>(() =>
  loginTenant.value === 'collabo' ? 'logoutCollabo' : 'logoutLocal'
)
const requiresCollaboLogout = computed<boolean>(
  () => logoutMenuKey.value === 'logoutCollabo'
)

/** メニュー表示FG */
const drawer = ref<boolean>(false)
/** モバイルFG */
const { mobile } = useDisplay()

const logoutAbandonDialog = ref<boolean>(false)

/**
 * props　項目
 */
interface Props {
  menuViewFg?: boolean
  unsettledAcctFg?: boolean
  isMSUser?: boolean
  subTitle?: string
  kikakuName?: string
}
/**
 * props　デフォルト値
 */
const props = withDefaults(defineProps<Props>(), {
  menuViewFg: false,
  unsettledAcctFg: false,
  isMSUser: true,
  subTitle: '',
  kikakuName: '',
})

/**
 * 空のメソッド リストにクリック時のメソッドを指定するために使用
 */
const empty = () => {}

/**
 * コラボポータルトップ画面を開く
 */
const redirectCOLLABOPortal = (): void => {
  openUrl(window.location.origin + '/collabo')
}

/**
 * 納品予定サービスを開く
 */
const redirectNouhin = (): void => {
  openUrl(window.location.origin + '/nouhin')
}

/**
 * 操作マニュアル画面を開く
 */
const redirectManual = (): void => {
  openPDF(window.location.origin + '/manual')
}

/**
 * 利用規約画面を開く
 */
const redirectTerms = (): void => {
  openPDF(window.location.origin + '/terms')
}

/**
 * 所属医療機関確認画面を開く際にcookieを設定する
 * メニューからの遷移なので、cookie値を3に設定する
 */
const CheckMedical = (): void => {
  setSzkIkGmnKbn('3')
}

/**
 * コラボポータルプロファイル変更画面を開くこと
 */
const redirectProfileChange = (): void => {
  openUrl(window.location.origin + '/profile')
}

/**
 * メニューを閉じる
 */
const closeMenu = (): void => {
  drawer.value = false
}

interface HeaderMenuEntry {
  title: string
  link: string
  href: string
  class: string
  onClick: () => void | Promise<void>
}

type MenuKey =
  | 'requestInput' // 依頼入力
  | 'statusList' // 状況一覧
  | 'terms' // 規約
  | 'manual' // マニュアル
  | 'logoutLocal' // 独自認証ログアウト
  | 'logoutCollabo' // コラボID認証ログアウト

const createCloseItem = (): HeaderMenuEntry => ({
  title: '',
  link: '',
  href: '',
  class: '',
  onClick: closeMenu,
})

const createRouteItem = (
  title: string,
  link: string,
  beforeNavigate?: () => void
): HeaderMenuEntry => ({
  title,
  link,
  href: '',
  class: 'no_underline',
  onClick: () => {
    const exec = () => {
      beforeNavigate?.()
      closeMenu()
      router.push(link)
    }

    if (confirmRequired.value) {
      pendingAction.value = exec
      confirmAbandonDialog.value = true
    } else {
      exec()
    }
  },
})

const createActionItem = (
  title: string,
  action: () => void | Promise<void>
): HeaderMenuEntry => ({
  title,
  link: '',
  href: '',
  class: '',
  onClick: () => {
    const exec = () => {
      closeMenu()
      void action()
    }

    if (confirmRequired.value) {
      pendingAction.value = exec
      confirmAbandonDialog.value = true
      if (title === 'ログアウト') {
      logoutAbandonDialog.value = true
      }
    } else {
      exec()
    }
  },
})

const encodeBase64Url = (value: string): string => {
  const utf8Bytes = new TextEncoder().encode(value)
  const base64String = btoa(String.fromCharCode(...utf8Bytes))
  return base64String.replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '')
}

const buildRequestParameterN = (
  mode: number,
  nohinkahiJohoId = '',
  nouhinKahiCd = ''
): string => {
  const payload = {
    mode,
    nohinkahiJohoId,
    nouhinKahiCd,
    kikakuNm: props.kikakuName,
  }
  return encodeBase64Url(JSON.stringify(payload))
}

const hasDeliveryInputRole = (): boolean => {
  return (authRole.value & 0b0100) !== 0
}

const logoutLocalAction = async (): Promise<void> => {
  await performLogout()
}

const logoutCollaboAction = async (): Promise<void> => {
  const target = logoutUrl.value?.trim() || undefined
  await performLogout(target)
}

const baseMenu: Record<MenuKey, () => HeaderMenuEntry> = {
  requestInput: () =>
    createRouteItem('依頼入力', Paths.DeliveryRequestInput, () => {
      setRequestParameterN(buildRequestParameterN(registerMode))
    }),
  statusList: () => createRouteItem('状況一覧', Paths.SPSaleAchiveList),
  terms: () => createActionItem('規約', redirectTerms),
  manual: () => createActionItem('マニュアル', redirectManual),
  logoutLocal: () => createActionItem('ログアウト', logoutLocalAction),
  logoutCollabo: () => createActionItem('ログアウト', logoutCollaboAction),
}

const items: Ref<HeaderMenuEntry[]> = ref([createCloseItem()])

const buildMenu = (keys: MenuKey[]): HeaderMenuEntry[] => {
  return [createCloseItem(), ...keys.map((k) => baseMenu[k]())]
}

const isJudgeListMode = (route: RouteLocationNormalizedLoaded): boolean => {
  const qm =
    (route.query.listMode as string) || (route.query.mode as string) || ''
  if (qm.toLowerCase() === 'judge') return true
  if (qm.toLowerCase() === 'request') return false

  try {
    const m = (sessionStorage.getItem('deliveryListMode') || '').toLowerCase()
    if (m === 'judge') return true
    if (m === 'request') return false
  } catch {}

  if (!hasDeliveryInputRole()) return true
  return false
}

type MenuPattern = 'local' | 'collaboRequired' | 'collaboOptional'

const LOCAL_ROUTES = new Set<string>([
  Names.PatientIdList,
  Names.PatientIdInput,
  Names.DeliveryRequestPossibilityInput,
])

const COLLABO_REQUIRED_ROUTES = new Set<string>([Names.DeliveryRequestInput])

const COLLABO_OPTIONAL_ROUTES = new Set<string>([
  Names.SPSaleAchiveList,
  Names.SPStatusPatientIdInput,
  Names.ReturnCancelInput,
  Names.SPMedicalCaseInput,
])

const resolveMenuPattern = (
  route: RouteLocationNormalizedLoaded
): MenuPattern => {
  const name = typeof route.name === 'string' ? route.name : undefined

  if (!name) {
    return 'collaboOptional'
  }

  if (LOCAL_ROUTES.has(name)) {
    return 'local'
  }

  if (name === Names.DeliveryRequestList) {
    return isJudgeListMode(route) ? 'local' : 'collaboRequired'
  }

  if (COLLABO_REQUIRED_ROUTES.has(name)) {
    return 'collaboRequired'
  }

  if (COLLABO_OPTIONAL_ROUTES.has(name)) {
    return 'collaboOptional'
  }

  return 'collaboOptional'
}

const buildMenuKeys = (pattern: MenuPattern, logoutKey: MenuKey): MenuKey[] => {
  if (pattern === 'local') {
    return ['terms', 'manual', logoutKey]
  }

  const keys: MenuKey[] = []
  if (
    pattern === 'collaboRequired' ||
    (pattern === 'collaboOptional' && hasDeliveryInputRole())
  ) {
    keys.push('requestInput')
  }
  keys.push('statusList', logoutKey)
  return keys
}

const updateMenu = (route: RouteLocationNormalizedLoaded): void => {
  const pattern = resolveMenuPattern(route)
  items.value = buildMenu(buildMenuKeys(pattern, logoutMenuKey.value))
}

watch(
  () => router.currentRoute.value,
  (to) => {
    updateMenu(to)
  },
  { immediate: true }
)

watch(loginTenant, () => {
  updateMenu(router.currentRoute.value)
})

/**
 * 初期表示
 */
onMounted(async (): Promise<void> => {
  // システム設定値取得
  await getSystemSettings()
  updateMenu(router.currentRoute.value)
})

/** システム設定値取得 */
const getSystemSettings: () => Promise<void> = async () => {
  const res: GetResponse = (await apiGetSystemSettings.get()) as GetResponse

  const isAuthError =
    res.nb_err_cod === '401' ||
    res.nb_err_cod === '403' ||
    res.nb_err_cod === '440' ||
    res.nb_err_cod === '500'

  if (
    res.nb_err_cod.toString() !== '200' ||
    !res.pass_change_url ||
    (requiresCollaboLogout.value && !res.logout_url)
  ) {
    if (isAuthError) {
      return
    }
    // システムエラー画面遷移
    router.push(Paths.ERROR)
    return
  }
  // 取得データを設定する
  passChangeUrl.value = res.pass_change_url
  logoutUrl.value = res.logout_url || ''
}

/**
 * パスワード変更リンク押下処理
 */
function passwordChange(): void {
  window.location.href = passChangeUrl.value
}

/**
 * PCの場合別タブで開き、スマホの場合同じ画面でPDFを開く
 * @param url URL
 */
function openPDF(url: string): void {
  fetch(url, { mode: 'no-cors' }).then((response) => {
    // URLのステータスチェック
    if (response.status === 404) {
      return
    } else if (response.status === 200) {
      // 引数のURLを開く
      if (mobile.value) {
        // モバイルの場合同一ウィンドウ上で開く
        window.location.href = url
      } else {
        // モバイルでない場合、別タブで開く
        platformTrans(url)
      }
    }
  })
}

/**
 * PCの場合別タブで開き、スマホの場合同じ画面で開く
 * @param url URL
 */
async function openUrl(url: string): Promise<void> {
  await (await fetch(url, { mode: 'no-cors' })).text().then((response) => {
    if (response !== null && response !== '') {
      if (mobile.value) {
        // モバイルの場合同一ウィンドウ上で開く
        window.location.href = response
      } else {
        // モバイルでない場合、別タブで開く
        platformTrans(response)
      }
    }
  })
}
/**
 * 破棄確認ダイアログのOKボタン押下処理
 */
function onOkClick(): void {
  console.log('confirmAbandonDialog OK clicked1=>', confirmAbandonDialog.value)
  confirmAbandonDialog.value = false
  logoutAbandonDialog.value = false
  if (pendingAction.value) {
    void pendingAction.value()
    pendingAction.value = null
  }
  console.log('confirmAbandonDialog OK clicked2=>', confirmAbandonDialog.value)
}
const onAbandonCancel = () => {
  confirmAbandonDialog.value = false
  setTimeout(() => {
    logoutAbandonDialog.value = false
  }, 100)
}
</script>
<style lang="css" scoped>
@import '../../styles/style_Header';
</style>

<template>
  <div class="error">
    <div class="error_inner">
      <div class="error_content">
        <p class="error_ttl">システムエラー</p>
        <p class="error_text" style="font-weight: bold">
          予期しないエラーが発生しました。<br />ご迷惑をお掛けしますがログインしなおしてください。
        </p>
        <p class="error_text" style="font-weight: bold">
          エラーコード:{{ code }}
        </p>
        <c-btn class="error_button" text="戻る" @click="onclickBack()"></c-btn>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import CBtn from '../components/control/CBtn.vue'
import { ref, onMounted, inject } from 'vue'
import { setParams } from '@/util/errCodeParam'
import { performLogout } from '@/util/logout'
import { getAuthLoginTenant, type LoginTenant } from '@/util/cookies'
import { getSystemSettingsKey } from '@/util/keys'
import { GetSystemSettingsImpl } from '@/api/impl/getSystemSettings'
import type { GetResponse } from '@/types/getSystemSettings'

/** 画面表示コード */
const code = ref<string>('')
/** エラーコード */
const errCode = ref<string | unknown>('')
/** 前画面のURL */
const prevRoute = ref<string>('')
/** ログインテナント */
const loginTenant = ref<LoginTenant>(getAuthLoginTenant())
/** CollaboログアウトURL */
const collaboLogoutUrl = ref<string>('')

const apiGetSystemSettings = inject(
  getSystemSettingsKey,
  null
) as GetSystemSettingsImpl | null

/**
 * 戻るボタン押下処理
 */
async function onclickBack(): Promise<void> {
  // If a login tenant exists, the user has a session that needs to be logged out.
  // Otherwise, the user is not logged in, and we should just redirect to the root.
  if (loginTenant.value) {
    const target =
      loginTenant.value === 'collabo'
        ? await resolveCollaboLogoutUrl()
        : undefined
    // For 'collabo' users, if fetching the specific logout URL fails,
    // this will result in an incomplete logout (session might persist on the identity provider).
    await performLogout(target)
  } else {
    // No active session, just redirect to the root of the application to restart the flow.
    window.location.assign('/')
  }
}

//前画面のURL設定
const setPathFrom = (path: string) => {
  prevRoute.value = path
}

/**
 * 初期表示
 */
onMounted(async () => {
  //エラーコードを取得する。
  errCode.value = setParams.errCode

  if (loginTenant.value === 'collabo') {
    void fetchCollaboLogoutUrl()
  }

  //エラーコードが取得できない場合
  if (setParams.errCode === '') {
    code.value = '999999'
    return
  }

  //パラメータを初期化する。
  setParams.errCode = ''

  //リファラを取得する
  const ref = prevRoute.value

  // リファラ文字列を判別
  if (ref.length == 0) {
    return
  }

  code.value = ref + errCode.value
})

defineExpose({ setPathFrom })

const fetchCollaboLogoutUrl = async (): Promise<void> => {
  if (!apiGetSystemSettings) {
    return
  }
  try {
    const res = (await apiGetSystemSettings.get()) as GetResponse
    if (res.nb_err_cod.toString() === '200' && res.logout_url?.trim()) {
      collaboLogoutUrl.value = res.logout_url.trim()
    }
  } catch (error) {
    console.error('Failed to load Collabo logout URL', error)
  }
}

const resolveCollaboLogoutUrl = async (): Promise<string | undefined> => {
  if (!collaboLogoutUrl.value) {
    await fetchCollaboLogoutUrl()
  }
  return collaboLogoutUrl.value || undefined
}
</script>

<script lang="ts">
import { defineComponent, ComponentPublicInstance } from 'vue'

/**
 * 前画面のパス
 */
interface IInstance extends ComponentPublicInstance {
  setPathFrom(from: string): void
}

export default defineComponent({
  /**
   * 前画面のパスを取得する
   *  @param to 次のルート
   *  @param from 前のルート
   *  @param next パイプラインの次のフックに移動する関数
   */
  beforeRouteEnter(to, from, next) {
    next((vm) => {
      const instance = vm as IInstance
      const beforeId = from.meta.id !== '' ? from.meta.id : '999'
      instance.setPathFrom(String(beforeId))
    })
  },
})
</script>

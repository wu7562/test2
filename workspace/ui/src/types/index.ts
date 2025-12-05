/**
 * インデックスの設定
 * @property label - 表示文字列
 * @property id - 設定するid名
 * @property disabled - インデックスが非活性かどうか
 * @property regexp - indexに含まれるかどうかを判断するための正規表現
 */
export type Index = {
  label: string
  id: string
  disabled: boolean
  regexp: RegExp
}

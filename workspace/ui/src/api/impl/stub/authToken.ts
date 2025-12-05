// src/stub/authTokenStub.ts
import {jwtDecode} from "jwt-decode";

export const stubToken =
  "eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiJhZG1pbkBleGFtcGxlLmNvbSIsInVzZXJOYW1lIjoibmFtZSIsInJvbGUiOjIsInByb2plY3RJZCI6IjIxMzEzMSwzMjEzMTMyMTMsMjMxMzQxMiIsImpvYkNvZGUiOiIyMjIiLCJ1c2VySWQiOiJ1c2VyMDEiLCJjb21wYW55Q29kZSI6IjAwMSIsImRlcGFydG1lbnRDb2RlIjoiMDA1IiwiYnJhbmNoQ29kZSI6IjAyMCIsInNlY3Rpb25Db2RlIjoiMDMwIiwiaWF0IjoxNzU4MDgxMjYyLCJleHAiOjE3NTgwODQ4NjIsInRva2VuX3R5cGUiOiJjb2xsYWJvLXVzZXItdG9rZW4tZ2VuZXJhdG9yIn0.MPXOHKrwBgdnBAjZB7ldXfyRwV-HRmtH0FPqa8L4B-9ygTFgw9gOVusavwfjAXVH"

export interface AuthPayload {
  sub: string
  userName: string
  role: number
  projectId: string
  jobCode: string
  userId: string
  companyCode: string
  departmentCode: string
  branchCode: string
  sectionCode: string
  iat: number
  exp: number
  token_type: string
}

/**
 * スタブ用JWTトークンを生成
 * @param projectIds 企画IDの配列（カンマ区切りの文字列でも可）
 * @returns JWTトークン
 */
export function createStubAuthToken(
  projectIds: string[] | string = ["213131", "321313213", "2313412"]
): string {
  const projectIdStr = Array.isArray(projectIds) ? projectIds.join(",") : projectIds

  const payload: AuthPayload = {
    sub: "admin@example.com",
    userName: "name",
    role: 2,
    projectId: projectIdStr,
    jobCode: "222",
    userId: "user01",
    companyCode: "001",
    departmentCode: "005",
    branchCode: "020",
    sectionCode: "030",
    iat: Math.floor(Date.now() / 1000),
    exp: Math.floor(Date.now() / 1000) + 60 * 30,
    token_type: "collabo-user-token-generator",
  }

  // ⚠️ ここでは「署名しない」簡易Stub。もし署名したいなら jsonwebtoken を使う。
  // Base64エンコードした header.payload.signature っぽい文字列を返す簡易版
  return btoa(JSON.stringify({ alg: "HS384", typ: "JWT" })) + "." +
         btoa(JSON.stringify(payload)) + "." +
         "stub-signature"
}

/**
 * JWTをdecodeして現在のユーザーを返す
 */
export function getCurrentUser(
  token: string = stubToken
): (AuthPayload & { projectIds: string[] }) | null {
  if (!token) return null

  try {
    const decoded = jwtDecode<AuthPayload>(token) // ✅ OK
    const projectIds = decoded.projectId?.split(",").map(id => id.trim()) || []
    return { ...decoded, projectIds }
  } catch (e) {
    console.error("JWT decode error", e)
    return null
  }
}

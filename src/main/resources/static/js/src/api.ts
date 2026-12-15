// Spring Boot の REST API を呼び出すクライアント
// 認証はセッション(Cookie: JSESSIONID)ベース。更新系リクエストには CSRF トークンを付与する。

import axios from 'axios';

export type User = {
  id: number;
  userName: string;
  email: string;
  roles: string[];
};

export class AuthError extends Error {}

const CSRF_COOKIE = 'XSRF-TOKEN';
const CSRF_HEADER = 'X-XSRF-TOKEN';

/** CSRF トークンが必要なメソッド */
const CSRF_METHODS = ['post', 'put', 'patch', 'delete'];

function readCookie(name: string): string | null {
  const prefix = `${name}=`;
  const found = document.cookie.split('; ').find((c) => c.startsWith(prefix));
  return found ? decodeURIComponent(found.substring(prefix.length)) : null;
}

/**
 * CSRF トークンを取得する。
 * ログイン/ログアウト時にトークンは破棄されるため、Cookie に無ければ /api/csrf を呼んで再発行させる。
 * (interceptor から呼ばれるため、ここでは api インスタンスではなく素の axios を使う)
 */
async function getCsrfToken(): Promise<string> {
  let token = readCookie(CSRF_COOKIE);
  if (!token) {
    await axios.get('/api/csrf', { headers: { Accept: 'application/json' } });
    token = readCookie(CSRF_COOKIE);
  }
  if (!token) {
    throw new Error('CSRFトークンを取得できませんでした');
  }
  return token;
}

/** アプリ共通の axios インスタンス */
export const api = axios.create({
  headers: {
    Accept: 'application/json',
  },
  withCredentials: true,
});

// 更新系リクエストには毎回最新の CSRF トークンを X-XSRF-TOKEN ヘッダーに付与する
api.interceptors.request.use(async (config) => {
  const method = (config.method ?? 'get').toLowerCase();
  if (CSRF_METHODS.includes(method)) {
    config.headers.set(CSRF_HEADER, await getCsrfToken());
  }
  return config;
});

/** ログイン中のユーザーを取得する。未ログインなら null。 */
export async function fetchCurrentUser(): Promise<User | null> {
  try {
    const res = await api.get<User>('/api/me');
    return res.data;
  } catch (e) {
    if (axios.isAxiosError(e) && e.response?.status === 401) {
      return null;
    }
    const status = axios.isAxiosError(e) ? e.response?.status : undefined;
    throw new Error(`ユーザー情報の取得に失敗しました (${status ?? 'network error'})`);
  }
}

/**
 * Spring Security のフォームログイン(/api/login)で認証する。
 * rememberMe が true の場合、ブラウザを閉じてもログイン状態を保持する。
 */
export async function login(email: string, password: string, rememberMe: boolean): Promise<User> {
  try {
    const res = await api.post<User>(
      '/api/login',
      new URLSearchParams({ email, password, rememberMe: String(rememberMe) }),
    );
    return res.data;
  } catch (e) {
    if (axios.isAxiosError(e) && e.response?.status === 401) {
      throw new AuthError('メールアドレスまたはパスワードが正しくありません');
    }
    const status = axios.isAxiosError(e) ? e.response?.status : undefined;
    throw new Error(`ログインに失敗しました (${status ?? 'network error'})`);
  }
}

/** ログアウトする。 */
export async function logout(): Promise<void> {
  try {
    await api.post('/api/logout');
  } catch (e) {
    const status = axios.isAxiosError(e) ? e.response?.status : undefined;
    throw new Error(`ログアウトに失敗しました (${status ?? 'network error'})`);
  }
}

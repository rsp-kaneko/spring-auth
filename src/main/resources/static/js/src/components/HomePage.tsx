import { useState } from 'react';
import { logout, type User } from '../api';

type Props = {
  user: User;
  onLogout: () => void;
};

export default function HomePage({ user, onLogout }: Props) {
  const [error, setError] = useState<string | null>(null);

  const handleLogout = async () => {
    setError(null);
    try {
      await logout();
      onLogout();
    } catch {
      setError('ログアウトに失敗しました');
    }
  };

  return (
    <main className="card">
      <h1>ようこそ、{user.userName} さん</h1>
      <dl>
        <dt>メールアドレス</dt>
        <dd>{user.email}</dd>
        <dt>権限</dt>
        <dd>{user.roles.join(', ')}</dd>
      </dl>
      {error && (
        <p className="error" role="alert">
          {error}
        </p>
      )}
      <button type="button" onClick={handleLogout}>
        ログアウト
      </button>
    </main>
  );
}

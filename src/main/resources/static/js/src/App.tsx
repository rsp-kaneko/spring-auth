import { useEffect } from 'react';
import { fetchCurrentUser } from './api';
import LoginPage from './components/LoginPage';
import HomePage from './components/HomePage';
import { useRootContext } from './contexts/RootContext';

export default function App() {
  const {AUTH, SET_AUTH} = useRootContext()

  // 初回表示時にセッションが有効か確認する
  useEffect(() => {
    fetchCurrentUser()
      .then((user) => SET_AUTH(user ? { status: 'authenticated', user } : { status: 'guest' }))
      .catch(() => SET_AUTH({ status: 'guest' }));
  }, []);

  switch (AUTH.status) {
    case 'loading':
      return <p className="loading">読み込み中...</p>;
    case 'guest':
      return <LoginPage onLogin={(user) => SET_AUTH({ status: 'authenticated', user })} />;
    case 'authenticated':
      return <HomePage user={AUTH.user} onLogout={() => SET_AUTH({ status: 'guest' })} />;
  }
}

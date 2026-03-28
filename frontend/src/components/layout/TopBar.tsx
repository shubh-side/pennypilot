import { Bell, LogOut } from 'lucide-react';
import { useAuth } from '../../hooks/useAuth';

export default function TopBar() {
  const { user, logout } = useAuth();

  return (
    <header className="flex h-16 items-center justify-between border-b border-surface-800 bg-surface-900 px-6">
      <div>
        <h1 className="text-lg font-semibold text-surface-100">
          Welcome back, {user?.displayName?.split(' ')[0]}
        </h1>
      </div>
      <div className="flex items-center gap-3">
        <button
          type="button"
          className="relative rounded-lg p-2 text-surface-400 transition-colors hover:bg-surface-800 hover:text-surface-200 cursor-pointer"
          aria-label="Notifications"
        >
          <Bell className="h-5 w-5" />
        </button>
        <div className="h-6 w-px bg-surface-700" />
        <button
          type="button"
          onClick={logout}
          className="flex items-center gap-2 rounded-lg p-2 text-surface-400 transition-colors hover:bg-surface-800 hover:text-surface-200 cursor-pointer"
          aria-label="Log out"
        >
          <LogOut className="h-5 w-5" />
          <span className="hidden text-sm sm:inline">Logout</span>
        </button>
      </div>
    </header>
  );
}

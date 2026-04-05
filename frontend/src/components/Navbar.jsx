import { Link, NavLink } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';
import { useNotifications } from '../context/NotificationContext';

export default function Navbar() {
  const { user, logout } = useAuth();
  const { cart } = useCart();
  const { notifications } = useNotifications();
  const unreadCount = notifications.filter((notification) => !notification.read).length;

  return (
    <header className="sticky top-0 z-30 border-b border-white/60 bg-white/85 backdrop-blur-xl">
      <div className="mx-auto flex max-w-7xl items-center justify-between px-4 py-4 lg:px-8">
        <Link to="/" className="font-display text-2xl font-extrabold text-ink">SmartPrice Sync</Link>
        <nav className="flex items-center gap-6 text-sm font-semibold text-ink/80">
          <NavLink to="/" className="hover:text-coral">Explore</NavLink>
          <NavLink to="/cart" className="hover:text-coral">Cart ({cart.items.length})</NavLink>
          {user ? (
            <>
              <NavLink to="/notifications" className="hover:text-coral">Alerts ({unreadCount})</NavLink>
              <span className="rounded-full bg-sand px-3 py-2">{user.fullName}</span>
              <button onClick={logout} className="rounded-full bg-ink px-4 py-2 text-white">Logout</button>
            </>
          ) : (
            <>
              <NavLink to="/login" className="hover:text-coral">Login</NavLink>
              <NavLink to="/register" className="rounded-full bg-coral px-4 py-2 text-white">Register</NavLink>
            </>
          )}
        </nav>
      </div>
    </header>
  );
}


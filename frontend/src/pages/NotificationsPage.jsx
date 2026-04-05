import { useEffect } from 'react';
import { useNotifications } from '../context/NotificationContext';

export default function NotificationsPage() {
  const { notifications, refreshNotifications, markRead } = useNotifications();

  useEffect(() => {
    refreshNotifications();
  }, []);

  return (
    <main className="mx-auto max-w-5xl px-4 py-10 lg:px-8">
      <div className="rounded-[2rem] bg-white p-8 shadow-soft">
        <h1 className="font-display text-4xl font-extrabold">SmartPrice Sync Alerts</h1>
        <p className="mt-3 text-slate-500">Products you track can notify you automatically when the best available deal reaches its cheapest recorded level and it is a good day to buy.</p>
        <div className="mt-8 space-y-4">
          {notifications.length === 0 ? (
            <div className="rounded-3xl bg-sand p-6 text-slate-500">No notifications yet. Enable the cheapest-day alert from a product page to get automatic buy suggestions.</div>
          ) : notifications.map((notification) => (
            <article key={notification.id} className={`rounded-3xl border p-5 ${notification.read ? 'border-slate-100 bg-slate-50' : 'border-coral/30 bg-coral/5'}`}>
              <div className="flex flex-col gap-3 lg:flex-row lg:items-center lg:justify-between">
                <div>
                  <h2 className="text-lg font-bold text-ink">{notification.productName}</h2>
                  <p className="mt-1 text-sm text-slate-600">{notification.message}</p>
                  <p className="mt-2 text-xs uppercase tracking-[0.25em] text-slate-400">{new Date(notification.createdAt).toLocaleString()}</p>
                </div>
                {!notification.read && (
                  <button onClick={() => markRead(notification.id)} className="rounded-full bg-ink px-4 py-2 text-sm font-bold text-white">
                    Mark Read
                  </button>
                )}
              </div>
            </article>
          ))}
        </div>
      </div>
    </main>
  );
}


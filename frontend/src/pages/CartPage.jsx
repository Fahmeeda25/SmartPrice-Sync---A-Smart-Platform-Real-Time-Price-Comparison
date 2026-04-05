import { useCart } from '../context/CartContext';

export default function CartPage() {
  const { cart, removeFromCart } = useCart();

  return (
    <main className="mx-auto max-w-5xl px-4 py-10 lg:px-8">
      <div className="rounded-[2rem] bg-white p-8 shadow-soft">
        <h1 className="font-display text-4xl font-extrabold">Your Cart</h1>
        <div className="mt-8 space-y-4">
          {cart.items.map((item) => (
            <article key={item.id} className="flex flex-col gap-4 rounded-3xl border border-slate-100 p-4 lg:flex-row lg:items-center lg:justify-between">
              <div className="flex items-center gap-4">
                <img src={item.imageUrl} alt={item.productName} className="h-20 w-20 rounded-2xl object-cover" />
                <div>
                  <h2 className="text-lg font-bold">{item.productName}</h2>
                  <p className="text-sm text-slate-500">Quantity {item.quantity}</p>
                </div>
              </div>
              <div className="flex items-center gap-4">
                <strong className="text-xl">INR {item.lineTotal}</strong>
                <button onClick={() => removeFromCart(item.productId)} className="rounded-full border px-4 py-2">Remove</button>
              </div>
            </article>
          ))}
        </div>
        <div className="mt-8 flex items-center justify-between rounded-3xl bg-sand p-6 text-xl font-bold">
          <span>Total</span>
          <span>INR {cart.total}</span>
        </div>
      </div>
    </main>
  );
}

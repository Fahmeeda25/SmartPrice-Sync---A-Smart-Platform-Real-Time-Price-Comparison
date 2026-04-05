import { Link } from 'react-router-dom';

export default function ProductCard({ product, onAddToCart }) {
  return (
    <article className="group overflow-hidden rounded-[2rem] bg-white shadow-soft transition hover:-translate-y-1">
      <div className="relative h-60 overflow-hidden bg-slate-100">
        <img src={product.imageUrl} alt={product.name} className="h-full w-full object-cover transition duration-500 group-hover:scale-105" />
        <span className="absolute left-4 top-4 rounded-full bg-white/90 px-3 py-1 text-xs font-bold text-teal">{product.category}</span>
      </div>
      <div className="space-y-4 p-5">
        <div>
          <p className="text-sm font-semibold text-coral">{product.brand}</p>
          <h3 className="mt-1 text-lg font-extrabold text-ink">{product.name}</h3>
          <p className="mt-2 text-sm text-slate-500">Rating {product.rating} • {product.reviewCount} reviews</p>
        </div>
        <div className="flex items-end justify-between">
          <div>
            <p className="text-xs uppercase tracking-[0.25em] text-slate-400">Best deal</p>
            <p className="text-2xl font-extrabold text-ink">INR {product.bestPrice}</p>
            <p className="text-sm text-slate-500">{product.bestSource}</p>
          </div>
          <span className={`rounded-full px-3 py-1 text-xs font-bold ${product.availableOffline ? 'bg-emerald-100 text-emerald-700' : 'bg-slate-100 text-slate-600'}`}>
            {product.availableOffline ? 'Offline available' : 'Online only'}
          </span>
        </div>
        <div className="flex gap-3">
          <Link to={`/products/${product.id}`} className="flex-1 rounded-full border border-ink px-4 py-3 text-center font-bold text-ink">View</Link>
          <button onClick={() => onAddToCart(product.id)} className="flex-1 rounded-full bg-coral px-4 py-3 font-bold text-white">Add</button>
        </div>
      </div>
    </article>
  );
}

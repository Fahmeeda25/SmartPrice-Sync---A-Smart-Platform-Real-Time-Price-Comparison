export default function StoreList({ stores }) {
  return (
    <section className="rounded-[2rem] bg-white p-6 shadow-soft">
      <h2 className="font-display text-2xl font-bold">Nearby Chennai Stores</h2>
      <p className="mt-2 text-sm text-slate-500">Distance and travel time are calculated from your current location when location access is enabled.</p>
      <div className="mt-5 space-y-4">
        {stores.map((store) => (
          <article key={`${store.storeId}-${store.storeName}`} className="rounded-2xl border border-slate-100 p-4">
            <div className="flex flex-col gap-3 lg:flex-row lg:items-center lg:justify-between">
              <div>
                <h3 className="text-lg font-bold">{store.storeName}</h3>
                <p className="text-sm text-slate-500">{store.address}</p>
                <p className="mt-1 text-sm text-slate-500">{store.phoneNumber} • {store.category}</p>
              </div>
              <div className="grid grid-cols-2 gap-3 text-sm lg:grid-cols-5">
                <div><span className="block text-slate-400">Distance</span><strong>{store.distanceKm} km</strong></div>
                <div><span className="block text-slate-400">Travel</span><strong>{store.estimatedTravelMinutes} min</strong></div>
                <div><span className="block text-slate-400">Price</span><strong>INR {store.price}</strong></div>
                <div><span className="block text-slate-400">Stock</span><strong>{store.stock}</strong></div>
                <div><span className="block text-slate-400">Availability</span><strong>{store.available ? 'Available' : 'Unavailable'}</strong></div>
              </div>
            </div>
            <div className="mt-4 flex flex-wrap gap-3">
              <a href={store.directionsUrl} target="_blank" rel="noreferrer" className="rounded-full bg-ink px-4 py-2 text-sm font-bold text-white">
                Open Directions
              </a>
              <a href={`tel:${store.phoneNumber}`} className="rounded-full border border-slate-200 px-4 py-2 text-sm font-bold text-ink">
                Call Store
              </a>
            </div>
          </article>
        ))}
      </div>
    </section>
  );
}

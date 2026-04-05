export default function PriceComparisonPanel({ listings, bestDealLabel, bestDealSource }) {
  return (
    <section className="rounded-[2rem] bg-white p-6 shadow-soft">
      <div className="flex items-center justify-between gap-4">
        <div>
          <h2 className="font-display text-2xl font-bold">SmartPrice Sync Comparison</h2>
          <p className="text-sm text-slate-500">{bestDealLabel} from {bestDealSource}</p>
        </div>
      </div>
      <div className="mt-5 overflow-hidden rounded-2xl border border-slate-100">
        <table className="w-full text-left text-sm">
          <thead className="bg-sand">
            <tr>
              <th className="px-4 py-3">Platform</th>
              <th className="px-4 py-3">Price</th>
              <th className="px-4 py-3">Shipping</th>
              <th className="px-4 py-3">Stock</th>
              <th className="px-4 py-3">Link</th>
            </tr>
          </thead>
          <tbody>
            {listings.map((listing) => (
              <tr key={listing.id} className="border-t border-slate-100">
                <td className="px-4 py-3 font-semibold">{listing.platformName}</td>
                <td className="px-4 py-3">INR {listing.price}</td>
                <td className="px-4 py-3">INR {listing.shippingCost}</td>
                <td className="px-4 py-3">{listing.inStock ? 'In stock' : 'Out of stock'}</td>
                <td className="px-4 py-3"><a href={listing.productUrl} className="text-coral" target="_blank" rel="noreferrer">Open</a></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}


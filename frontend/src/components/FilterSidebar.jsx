const categories = ['Electronics', 'Mobile phones', 'Laptops', 'Clothing', 'Home appliances', 'Fashion', 'Footwear'];
const sortOptions = [
  { value: 'priceAsc', label: 'Lowest price' },
  { value: 'priceDesc', label: 'Highest price' },
  { value: 'rating', label: 'Highest rating' },
];

export default function FilterSidebar({ filters, setFilters }) {
  return (
    <aside className="rounded-[2rem] bg-white p-5 shadow-soft">
      <h3 className="font-display text-xl font-bold">Filters</h3>
      <div className="mt-5 space-y-4 text-sm">
        <div>
          <label className="mb-2 block font-semibold">Category</label>
          <select value={filters.category} onChange={(e) => setFilters((f) => ({ ...f, category: e.target.value }))} className="w-full rounded-xl border px-3 py-3">
            <option value="">All categories</option>
            {categories.map((category) => <option key={category}>{category}</option>)}
          </select>
        </div>
        <div>
          <label className="mb-2 block font-semibold">Brand</label>
          <input value={filters.brand} onChange={(e) => setFilters((f) => ({ ...f, brand: e.target.value }))} className="w-full rounded-xl border px-3 py-3" placeholder="Samsung, Nike..." />
        </div>
        <div>
          <label className="mb-2 block font-semibold">Minimum price</label>
          <input type="number" value={filters.minPrice} onChange={(e) => setFilters((f) => ({ ...f, minPrice: e.target.value }))} className="w-full rounded-xl border px-3 py-3" placeholder="500" />
        </div>
        <div>
          <label className="mb-2 block font-semibold">Maximum price</label>
          <input type="number" value={filters.maxPrice} onChange={(e) => setFilters((f) => ({ ...f, maxPrice: e.target.value }))} className="w-full rounded-xl border px-3 py-3" placeholder="50000" />
        </div>
        <div>
          <label className="mb-2 block font-semibold">Sort by</label>
          <select value={filters.sortBy} onChange={(e) => setFilters((f) => ({ ...f, sortBy: e.target.value }))} className="w-full rounded-xl border px-3 py-3">
            {sortOptions.map((option) => <option key={option.value} value={option.value}>{option.label}</option>)}
          </select>
        </div>
      </div>
    </aside>
  );
}

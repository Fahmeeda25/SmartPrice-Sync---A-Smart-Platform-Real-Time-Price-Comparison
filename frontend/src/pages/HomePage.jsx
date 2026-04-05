import { useEffect, useState } from 'react';
import FilterSidebar from '../components/FilterSidebar';
import Pagination from '../components/Pagination';
import ProductCard from '../components/ProductCard';
import SearchBar from '../components/SearchBar';
import { adminApi, productApi } from '../services/api';
import { useCart } from '../context/CartContext';
import { useAuth } from '../context/AuthContext';

export default function HomePage() {
  const [filters, setFilters] = useState({ query: '', category: '', brand: '', minPrice: '', maxPrice: '', sortBy: 'priceAsc' });
  const [page, setPage] = useState(0);
  const [products, setProducts] = useState({ content: [], totalPages: 0, totalElements: 0 });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [adminMessage, setAdminMessage] = useState('');
  const { addToCart } = useCart();
  const { user } = useAuth();

  useEffect(() => {
    loadProducts();
  }, [page, filters.category, filters.brand, filters.minPrice, filters.maxPrice, filters.sortBy]);

  const loadProducts = async (overrideQuery) => {
    setLoading(true);
    setError('');
    try {
      const { data } = await productApi.getProducts({
        page,
        size: 12,
        query: overrideQuery ?? filters.query,
        category: filters.category || undefined,
        brand: filters.brand || undefined,
        minPrice: filters.minPrice || undefined,
        maxPrice: filters.maxPrice || undefined,
        sortBy: filters.sortBy,
      });
      setProducts(data);
    } catch (err) {
      setProducts({ content: [], totalPages: 0, totalElements: 0 });
      setError(err.response?.data?.message || 'Cannot connect to the backend. Make sure Spring Boot is running and the frontend API URL matches the backend port.');
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = async (event) => {
    event.preventDefault();
    setPage(0);
    await loadProducts();
  };

  const handleVoiceOrText = (query) => {
    setFilters((current) => ({ ...current, query }));
  };

  const handleAddToCart = async (productId) => {
    await addToCart(productId);
  };

  const importLocalDatasets = async () => {
    setAdminMessage('Importing Flipkart, Myntra, and Zepto files. Large files can take some time...');
    const { data } = await adminApi.loadLocalFiles();
    setAdminMessage(`Imported local datasets: ${JSON.stringify(data.localImportCounts)}. Total products: ${data.totalProducts}`);
    await loadProducts();
  };

  return (
    <main className="mx-auto max-w-7xl px-4 py-10 lg:px-8">
      <section className="grid gap-10 lg:grid-cols-[1.3fr_0.7fr] lg:items-center">
        <div>
          <p className="inline-flex rounded-full bg-white px-4 py-2 text-xs font-bold uppercase tracking-[0.35em] text-coral shadow-soft">Realtime marketplace intelligence</p>
          <h1 className="mt-6 font-display text-5xl font-extrabold leading-tight text-ink">SmartPrice Sync compares online and offline deals in one search.</h1>
          <p className="mt-5 max-w-2xl text-lg text-slate-600">Voice search, JWT-secured accounts, dynamic ingestion, best-deal detection, automatic cheapest-day alerts, and location-ranked offline inventory for electronics, fashion, appliances, and more.</p>
        </div>
        <div className="rounded-[2rem] bg-ink p-8 text-white shadow-soft">
          <p className="text-sm uppercase tracking-[0.35em] text-gold">Live signals</p>
          <div className="mt-6 grid grid-cols-2 gap-4">
            <div className="rounded-3xl bg-white/10 p-5"><strong className="block text-4xl font-extrabold">1000+</strong><span className="text-sm text-white/70">Products indexed</span></div>
            <div className="rounded-3xl bg-white/10 p-5"><strong className="block text-4xl font-extrabold">20+</strong><span className="text-sm text-white/70">Chennai stores seeded</span></div>
            <div className="rounded-3xl bg-white/10 p-5"><strong className="block text-4xl font-extrabold">3</strong><span className="text-sm text-white/70">Marketplace feeds</span></div>
            <div className="rounded-3xl bg-white/10 p-5"><strong className="block text-4xl font-extrabold">Alerts</strong><span className="text-sm text-white/70">Automatic cheapest-day notifications</span></div>
          </div>
        </div>
      </section>

      <section className="mt-10">
        <SearchBar value={filters.query} onChange={handleVoiceOrText} onSubmit={handleSearch} />
      </section>

      {user?.role === 'ROLE_ADMIN' && (
        <section className="mt-8 rounded-[2rem] bg-white p-6 shadow-soft">
          <div className="flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
            <div>
              <h2 className="font-display text-2xl font-bold">Admin Dataset Import</h2>
              <p className="mt-2 text-sm text-slate-500">Load the Flipkart CSV, Myntra CSV, and Zepto Excel datasets configured in the backend.</p>
            </div>
            <button onClick={importLocalDatasets} className="rounded-full bg-ink px-6 py-3 font-bold text-white">
              Import Local Datasets
            </button>
          </div>
          {adminMessage && <p className="mt-4 text-sm text-slate-600">{adminMessage}</p>}
        </section>
      )}

      <section className="mt-10 grid gap-8 lg:grid-cols-[280px_1fr]">
        <FilterSidebar filters={filters} setFilters={setFilters} />
        <div>
          <div className="mb-5 flex items-center justify-between">
            <div>
              <h2 className="font-display text-2xl font-bold">Popular comparisons</h2>
              <p className="text-sm text-slate-500">{products.totalElements} products matched your query.</p>
            </div>
          </div>
          {error && (
            <div className="mb-5 rounded-[1.5rem] border border-red-200 bg-red-50 p-5 text-sm text-red-700">
              <p className="font-bold">Products could not be loaded.</p>
              <p className="mt-2">{error}</p>
              <p className="mt-2">Current frontend API target: {import.meta.env.VITE_API_BASE_URL || 'http://localhost:8081/api'}</p>
            </div>
          )}
          {loading ? (
            <div className="rounded-[2rem] bg-white p-10 text-center shadow-soft">Loading live product intelligence...</div>
          ) : (
            products.content.length > 0 ? (
              <div className="grid gap-6 md:grid-cols-2 xl:grid-cols-3">
                {products.content.map((product) => <ProductCard key={product.id} product={product} onAddToCart={handleAddToCart} />)}
              </div>
            ) : (
              <div className="rounded-[2rem] bg-white p-10 text-center shadow-soft">
                No products are available yet. Start the backend and, if needed, import the local datasets from the admin section.
              </div>
            )
          )}
          <Pagination page={page} totalPages={products.totalPages} onPageChange={setPage} />
        </div>
      </section>
    </main>
  );
}


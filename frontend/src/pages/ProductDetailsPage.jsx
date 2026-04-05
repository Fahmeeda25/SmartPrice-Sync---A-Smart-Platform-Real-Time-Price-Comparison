import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import PriceComparisonPanel from '../components/PriceComparisonPanel';
import StoreList from '../components/StoreList';
import StoreMap from '../components/StoreMap';
import { alertApi, productApi } from '../services/api';
import { useCart } from '../context/CartContext';
import { useAuth } from '../context/AuthContext';
import { useNotifications } from '../context/NotificationContext';

export default function ProductDetailsPage() {
  const { productId } = useParams();
  const [product, setProduct] = useState(null);
  const [userLocation, setUserLocation] = useState(null);
  const [alertLoading, setAlertLoading] = useState(false);
  const { addToCart } = useCart();
  const { user } = useAuth();
  const { refreshNotifications } = useNotifications();

  useEffect(() => {
    navigator.geolocation?.getCurrentPosition(
      (position) => setUserLocation({ lat: position.coords.latitude, lng: position.coords.longitude }),
      () => setUserLocation({ lat: 13.0827, lng: 80.2707 })
    );
  }, []);

  useEffect(() => {
    async function loadProduct() {
      const params = userLocation ? { lat: userLocation.lat, lng: userLocation.lng } : undefined;
      const { data } = await productApi.getProduct(productId, params);
      setProduct(data);
    }
    loadProduct();
  }, [productId, userLocation?.lat, userLocation?.lng]);

  const toggleAlert = async () => {
    if (!user) {
      window.alert('Login first to enable auto notifications for the cheapest tracked day.');
      return;
    }
    setAlertLoading(true);
    try {
      if (product.alertSubscribed) {
        await alertApi.unsubscribe(product.id);
      } else {
        await alertApi.subscribe(product.id);
      }
      const params = userLocation ? { lat: userLocation.lat, lng: userLocation.lng } : undefined;
      const { data } = await productApi.getProduct(productId, params);
      setProduct(data);
      await refreshNotifications();
    } finally {
      setAlertLoading(false);
    }
  };

  if (!product) {
    return <main className="mx-auto max-w-7xl px-4 py-10">Loading product details...</main>;
  }

  return (
    <main className="mx-auto max-w-7xl px-4 py-10 lg:px-8">
      <section className="grid gap-8 lg:grid-cols-[1.05fr_0.95fr]">
        <div className="overflow-hidden rounded-[2rem] bg-white shadow-soft">
          <img src={product.imageUrl} alt={product.name} className="h-full min-h-[420px] w-full object-cover" />
        </div>
        <div className="rounded-[2rem] bg-white p-8 shadow-soft">
          <p className="text-sm font-bold uppercase tracking-[0.35em] text-coral">{product.category}</p>
          <h1 className="mt-4 font-display text-4xl font-extrabold">{product.name}</h1>
          <p className="mt-3 text-slate-600">{product.description}</p>
          <div className="mt-6 grid grid-cols-2 gap-4 lg:grid-cols-4">
            <div className="rounded-2xl bg-sand p-4"><span className="text-sm text-slate-500">Brand</span><strong className="mt-1 block">{product.brand}</strong></div>
            <div className="rounded-2xl bg-sand p-4"><span className="text-sm text-slate-500">Rating</span><strong className="mt-1 block">{product.rating}</strong></div>
            <div className="rounded-2xl bg-sand p-4"><span className="text-sm text-slate-500">Reviews</span><strong className="mt-1 block">{product.reviewCount}</strong></div>
            <div className="rounded-2xl bg-sand p-4"><span className="text-sm text-slate-500">Best deal</span><strong className="mt-1 block">INR {product.bestPrice}</strong></div>
          </div>
          <p className="mt-5 text-sm text-slate-500">
            {userLocation ? `Using your current location: ${userLocation.lat.toFixed(4)}, ${userLocation.lng.toFixed(4)}` : 'Enable location access to rank stores and open directions from where you are.'}
          </p>
          <div className="mt-5 rounded-3xl bg-sand p-4 text-sm text-slate-600">
            Turn on the auto-buy alert to get notified when this product reaches its cheapest tracked price and SmartPrice Sync suggests buying it that day.
          </div>
          <div className="mt-8 flex flex-wrap gap-3">
            <button onClick={async () => { await addToCart(product.id); }} className="rounded-full bg-coral px-6 py-3 font-bold text-white">Add to cart</button>
            <span className="rounded-full bg-ink px-6 py-3 font-bold text-white">{product.bestDealLabel}</span>
            <button onClick={toggleAlert} disabled={alertLoading} className="rounded-full border border-ink px-6 py-3 font-bold text-ink disabled:opacity-60">
              {product.alertSubscribed ? 'Disable Auto Buy Alert' : 'Notify Me On Cheapest Day'}
            </button>
          </div>
        </div>
      </section>

      <div className="mt-10 grid gap-8 xl:grid-cols-[1.05fr_0.95fr]">
        <PriceComparisonPanel listings={product.listings} bestDealLabel={product.bestDealLabel} bestDealSource={product.bestDealSource} />
        <StoreMap stores={product.nearbyStores} userLocation={userLocation} />
      </div>

      <div className="mt-10">
        <StoreList stores={product.nearbyStores} />
      </div>
    </main>
  );
}

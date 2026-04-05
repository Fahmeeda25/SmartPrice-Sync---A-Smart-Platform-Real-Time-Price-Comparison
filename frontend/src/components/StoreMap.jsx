import { GoogleMap, LoadScript, Marker } from '@react-google-maps/api';

const fallbackCenter = { lat: 13.0827, lng: 80.2707 };
const containerStyle = { width: '100%', height: '360px', borderRadius: '24px' };

export default function StoreMap({ stores, userLocation }) {
  const apiKey = import.meta.env.VITE_GOOGLE_MAPS_API_KEY;
  const center = userLocation || (stores[0] ? { lat: stores[0].latitude, lng: stores[0].longitude } : fallbackCenter);

  if (!apiKey) {
    return (
      <div className="rounded-[2rem] bg-white p-6 shadow-soft">
        <h2 className="font-display text-2xl font-bold">Map View</h2>
        <div className="mt-4 overflow-hidden rounded-3xl border border-slate-100">
          <iframe
            title="Chennai store map"
            width="100%"
            height="360"
            loading="lazy"
            allowFullScreen
            src={`https://www.google.com/maps?q=${center.lat},${center.lng}&z=12&output=embed`}
          />
        </div>
        <p className="mt-3 text-sm text-slate-500">Set `VITE_GOOGLE_MAPS_API_KEY` to enable interactive Google Maps markers.</p>
      </div>
    );
  }

  return (
    <div className="rounded-[2rem] bg-white p-6 shadow-soft">
      <h2 className="font-display text-2xl font-bold">Map View</h2>
      <div className="mt-4 overflow-hidden rounded-3xl">
        <LoadScript googleMapsApiKey={apiKey}>
          <GoogleMap mapContainerStyle={containerStyle} center={center} zoom={11}>
            {userLocation && <Marker position={userLocation} label="You" />}
            {stores.map((store) => (
              <Marker key={`${store.storeId}-${store.storeName}`} position={{ lat: store.latitude, lng: store.longitude }} label={store.storeName} />
            ))}
          </GoogleMap>
        </LoadScript>
      </div>
    </div>
  );
}

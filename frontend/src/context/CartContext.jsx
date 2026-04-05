import { createContext, useContext, useEffect, useState } from 'react';
import { cartApi } from '../services/api';
import { useAuth } from './AuthContext';

const CartContext = createContext(null);

export function CartProvider({ children }) {
  const { user } = useAuth();
  const [cart, setCart] = useState({ items: [], total: 0 });

  useEffect(() => {
    if (user) {
      refreshCart();
    } else {
      setCart({ items: [], total: 0 });
    }
  }, [user]);

  const refreshCart = async () => {
    if (!user) return;
    try {
      const { data } = await cartApi.getCart();
      setCart(data);
    } catch (error) {
      if (error.response?.status === 403) {
        setCart({ items: [], total: 0 });
      } else {
        throw error;
      }
    }
  };

  const addToCart = async (productId, quantity = 1) => {
    if (!user) {
      window.alert('Please log in before adding products to your cart.');
      return false;
    }
    try {
      const { data } = await cartApi.addItem({ productId, quantity });
      setCart(data);
      return true;
    } catch (error) {
      if (error.response?.status === 403) {
        window.alert('Your session is not authorized for cart actions. Please log in again.');
        return false;
      }
      throw error;
    }
  };

  const removeFromCart = async (productId) => {
    if (!user) {
      return false;
    }
    const { data } = await cartApi.removeItem(productId);
    setCart(data);
    return true;
  };

  return <CartContext.Provider value={{ cart, refreshCart, addToCart, removeFromCart }}>{children}</CartContext.Provider>;
}

export function useCart() {
  return useContext(CartContext);
}

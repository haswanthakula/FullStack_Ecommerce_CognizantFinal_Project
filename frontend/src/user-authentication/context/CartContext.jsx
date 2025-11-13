import React, { createContext, useContext, useState, useEffect } from 'react';
import { useAuth } from './AuthContext';
import {
  addToUserCart,
  updateCartItem,
  removeFromUserCart,
  clearUserCart,
  getUserCart,
  removeMultipleFromUserCart 
} from '../../product-management/api/productApi';

const CartContext = createContext();

export function useCart() {
  return useContext(CartContext);
}

export function CartProvider({ children }) {
  const { user, login, token } = useAuth();
  const [cart, setCart] = useState([]);

  useEffect(() => {
    if (user?.id && token) {
      fetchUserCart();
    } else {
      setCart([]);
    }
  }, [user?.id, token]);

  async function fetchUserCart() {
    if (!user?.id || !token) return;
    try {
      const latest = await getUserCart(user.id, token);
      const transformed = latest.map(item => ({
        id: item.id,
        title: item.title,
        thumbnail: item.thumbnail,
        description: item.description,
        price: item.price,
        quantity: item.quantity,
        category: item.category,
        brand: item.brand,
        unit: item.unit
      }));
      setCart(transformed);
      login({ user: { ...user, cart: transformed }, token });
    } catch (error) {
      console.error("Failed to fetch cart:", error);
    }
  }


  async function addToCart(itemToAdd) {
    if (!user?.id || !token) return;

    const quantityToAdd = itemToAdd.quantity || 1;
    const productId = itemToAdd.productId || itemToAdd.id;

    try {
      const existingItem = cart.find(item => item.id === productId);

      if (existingItem) {
        const newQuantity = existingItem.quantity + quantityToAdd;
        await updateCartItem(user.id, productId, newQuantity, token); 
      } else {
        await addToUserCart(user.id, productId, token); 

        if (quantityToAdd > 1) {
          await updateCartItem(user.id, productId, quantityToAdd, token);
        }
      }

      await fetchUserCart();

    } catch (error) {
      console.error("Add to cart failed:", error);
    }
  }


  async function updateQuantity(id, quantity) {
    if (!user?.id || !token) return;
    try {
      await updateCartItem(user.id, id, quantity, token);
      await fetchUserCart();
    } catch (error) {
      console.error("Update quantity failed:", error);
    }
  }

  async function removeFromCart(id) {
    if (!user?.id || !token) return;
    try {
      await removeFromUserCart(user.id, id, token);
      await fetchUserCart();
    } catch (error) {
      console.error("Remove from cart failed:", error);
    }
  }

  async function clearCart() {
    if (!user?.id || !token) return;
    try {
      await clearUserCart(user.id, token);
      await fetchUserCart();
    } catch (error) {
      console.error("Clear cart failed:", error);
    }
  }

  async function removeMultipleFromCart(productIds) {
    if (!user?.id || !token || !Array.isArray(productIds) || productIds.length === 0) return;
    try {
      await removeMultipleFromUserCart(user.id, productIds, token);
      await fetchUserCart();
    } catch (error) {
      console.error("Remove multiple items failed:", error);
    }
  }

  return (
    <CartContext.Provider
      value={{
        cart,
        addToCart,
        updateQuantity,
        removeFromCart,
        clearCart,
        fetchUserCart,
        removeMultipleFromCart
      }}
    >
      {children}
    </CartContext.Provider>
  );
}

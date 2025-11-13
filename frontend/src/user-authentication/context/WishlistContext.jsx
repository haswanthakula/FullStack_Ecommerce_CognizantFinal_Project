import React, { createContext, useContext, useState, useEffect } from 'react';
import { useAuth } from './AuthContext';
import {
  addToWishlist as addToWishlistAPI,
  removeFromUserWishlist,
  getUserWishlist
} from '../../product-management/api/productApi';

const WishlistContext = createContext();

export function useWishlist() {
  return useContext(WishlistContext);
}

export function WishlistProvider({ children }) {
  const { user, token, updateWishlistCount } = useAuth(); 
  const [wishlist, setWishlist] = useState([]);

  useEffect(() => {
    if (user?.id && token) {
      fetchUserWishlist();
    } else {
      setWishlist([]);
      updateWishlistCount?.(0); 
    }
  }, [user, token]);

  function addToWishlist(product) {
    if (!user?.id || !token) return;

    const alreadyExists = wishlist.some(item => item.id === product.id);
    if (alreadyExists) return;

    const updated = [...wishlist, product];
    setWishlist(updated);
    updateWishlistCount?.(updated.length); 

    addToWishlistAPI(user.id, product.id, token)
      .catch(err => {
        console.error("Add to wishlist failed:", err);
        setWishlist(prev => {
          const rollback = prev.filter(item => item.id !== product.id);
          updateWishlistCount?.(rollback.length); 
          return rollback;
        });
      });
  }

  function removeFromWishlist(id) {
    setWishlist(prev => {
      const updated = prev.filter(item => item.id !== id);
      updateWishlistCount?.(updated.length); 
      return updated;
    });
  }

  function removeFromWishlistAndSync(id) {
    if (!user?.id || !token) return;

    const updated = wishlist.filter(item => item.id !== id);
    setWishlist(updated);
    updateWishlistCount?.(updated.length);

    removeFromUserWishlist(user.id, id, token)
      .then(() => fetchUserWishlist())
      .catch(err => {
        console.error("Remove from wishlist failed:", err);
        setWishlist(prev => {
          updateWishlistCount?.(prev.length); 
          return [...prev];
        });
      });
  }

  async function fetchUserWishlist() {
    if (!user?.id || !token) return;
    try {
      const latest = await getUserWishlist(user.id, token);
      setWishlist(latest);
      updateWishlistCount?.(latest.length);
    } catch (err) {
      console.error("Failed to fetch wishlist:", err);
    }
  }

  function clearWishlist() {
    setWishlist([]);
    updateWishlistCount?.(0); 
  }

  return (
    <WishlistContext.Provider
      value={{
        wishlist,
        addToWishlist,
        removeFromWishlist,
        removeFromWishlistAndSync,
        clearWishlist,
        fetchUserWishlist
      }}
    >
      {children}
    </WishlistContext.Provider>
  );
}

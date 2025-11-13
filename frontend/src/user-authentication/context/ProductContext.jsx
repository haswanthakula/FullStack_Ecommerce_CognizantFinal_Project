import React, { createContext, useContext, useEffect, useState } from 'react';
import { handleResponse } from '../../product-management/api/productApi';

const ProductContext = createContext();

export function useProducts() {
  return useContext(ProductContext);
}

export function ProductProvider({ children }) {
  const [products, setProducts] = useState([]);

  useEffect(() => {
    fetch('/db1.json')
      .then(res => handleResponse(res))
      .then(data => setProducts(data.products || []))
      .catch(err => console.error('Failed to load local products db:', err));
  }, []);

  return (
    <ProductContext.Provider value={{ products }}>
      {children}
    </ProductContext.Provider>
  );
}

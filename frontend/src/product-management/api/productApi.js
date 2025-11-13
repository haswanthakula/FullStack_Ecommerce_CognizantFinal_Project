const BASE_URL = import.meta.env.VITE_API_URL;
const API_URL = `${BASE_URL}`;

export async function handleResponse(response) {
  const contentType = (response.headers.get('content-type') || '').toLowerCase();

  if (response.ok) {
    if (response.status === 204) return null;

    if (contentType.includes('application/json')) {
      return response.json();
    }

    return response.text();
  }

  try {
    if (contentType.includes('application/json')) {
      const errorData = await response.json();
      const message = errorData?.message || (typeof errorData === 'string' ? errorData : 'Something went wrong');
      const error = new Error(message);
      error.response = response;
      error.data = errorData;
      throw error;
    }

    const text = await response.text();
    const error = new Error(text || 'Something went wrong');
    error.response = response;
    error.data = text;
    throw error;
  } catch (parseErr) {
    try {
      const rawText = await response.text();
      const error = new Error(rawText || 'Something went wrong');
      error.response = response;
      error.data = rawText;
      throw error;
    } catch (finalErr) {
      throw new Error('Unknown response format from server');
    }
  }
}

export const fetchProducts = async (category = "") => {
  try {
    const url = category
      ? `${API_URL}/products?categories=${encodeURIComponent(category)}`
      : `${API_URL}/products`;

    const response = await fetch(url);
    return handleResponse(response);
  } catch (error) {
    console.error("Failed to fetch products from backend:", error);
    return [];
  }
};

export const fetchProductById = async (productId, token) => {
  try {
    const headers = {
      'Content-Type': 'application/json',
    };

    if (token) {
      headers['Authorization'] = `Bearer ${token}`;
    }

    const response = await fetch(`${API_URL}/products/${productId}`, {
      method: 'GET',
      headers: headers,
    });

    return handleResponse(response);
  } catch (error) {
    console.error(`Failed to fetch product ${productId}:`, error);
    return null;
  }
};

export const fetchDealProducts = async () => {
  try {
    const response = await fetch(`${API_URL}/products/deals`);
    return handleResponse(response);
  } catch (error) {
    console.error("Failed to fetch deal products:", error);
    return [];
  }
};

export const fetchFilteredProducts = async (filters) => {
  try {
    const params = new URLSearchParams();

    if (filters.searchTerm != null) params.append("search", filters.searchTerm);
    if (filters.brands?.length) filters.brands.forEach(b => params.append("brands", b));
    if (filters.categories?.length) filters.categories.forEach(c => params.append("categories", c));
    if (filters.priceMin) params.append("minPrice", filters.priceMin);
    if (filters.priceMax) params.append("maxPrice", filters.priceMax);
    if (filters.ratingMin) params.append("minRating", filters.ratingMin);
    if (filters.sortBy) params.append("sort", filters.sortBy);
    if (filters.page != null) params.append("page", filters.page - 1);
    if (filters.limit) params.append("size", filters.limit);

    const response = await fetch(`${API_URL}/products?${params.toString()}`);
    return handleResponse(response);
  } catch (error) {
    console.error("Failed to fetch filtered products:", error);
    return { content: [], totalPages: 0, totalElements: 0 };
  }
};

export const addProductReview = async (productId, reviewData, token) => {
    const response = await fetch(`${API_URL}/products/${productId}/reviews`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`,
      },
      body: JSON.stringify(reviewData),
    });

    return handleResponse(response);
};

export const addToWishlist = async (userId, productId, token) => {
  try {
    const response = await fetch(`${BASE_URL}/users/${userId}/wishlist/${productId}`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`,
      },
    });

    return handleResponse(response);
  } catch (error) {
    console.error("Wishlist error:", error);
    throw error;
  }
};

export const removeFromUserWishlist = async (userId, productId, token) => {
  try {
    const response = await fetch(`${BASE_URL}/users/${userId}/wishlist/${productId}`, {
      method: "DELETE",
      headers: {
        Authorization: `Bearer ${token}`,
      },
    });

    return handleResponse(response);
  } catch (error) {
    console.error("Remove wishlist error:", error);
    throw error;
  }
};

export const getUserWishlist = async (userId, token) => {
  try {
    const response = await fetch(`${BASE_URL}/users/${userId}/wishlist`, {
      headers: {
        Authorization: `Bearer ${token}`,
      },
    });

    return handleResponse(response);
  } catch (error) {
    console.error("Fetch wishlist error:", error);
    return [];
  }
};

export const addToUserCart = async (userId, productId, token) => {
  try {
    const response = await fetch(`${BASE_URL}/users/${userId}/cart/${productId}`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`,
      },
    });

    return handleResponse(response);
  } catch (error) {
    console.error("Cart error:", error);
    throw error;
  }
};

export const updateCartItem = async (userId, productId, quantity, token) => {
  try {
    const response = await fetch(`${BASE_URL}/users/${userId}/cart/${productId}`, {
      method: "PATCH",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`,
      },
      body: JSON.stringify({ quantity }),
    });

    return handleResponse(response);
  } catch (error) {
    console.error("Update cart error:", error);
    throw error;
  }
};

export const removeFromUserCart = async (userId, productId, token) => {
  try {
    const response = await fetch(`${BASE_URL}/users/${userId}/cart/${productId}`, {
      method: "DELETE",
      headers: {
        Authorization: `Bearer ${token}`,
      },
    });

    return handleResponse(response);
  } catch (error) {
    console.error("Remove cart error:", error);
    throw error;
  }
};

export const clearUserCart = async (userId, token) => {
  try {
    const response = await fetch(`${BASE_URL}/users/${userId}/cart`, {
      method: "DELETE",
      headers: {
        Authorization: `Bearer ${token}`,
      },
    });

    return handleResponse(response);
  } catch (error) {
    console.error("Clear cart error:", error);
    throw error;
  }
};

export const removeMultipleFromUserCart = async (userId, productIds, token) => {
  try {
    const response = await fetch(`${BASE_URL}/users/${userId}/cart/items`, {
      method: "DELETE",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`,
      },
      body: JSON.stringify({ productIds }),
    });

    return handleResponse(response);
  } catch (error) {
    console.error("Remove multiple cart items error:", error);
    throw error;
  }
};

export const getUserCart = async (userId, token) => {
  try {
    const response = await fetch(`${BASE_URL}/users/${userId}/cart`, {
      headers: {
        Authorization: `Bearer ${token}`,
      },
    });

    return handleResponse(response);
  } catch (error) {
    console.error("Fetch cart error:", error);
    return [];
  }
};

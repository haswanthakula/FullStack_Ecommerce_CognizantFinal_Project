import React, { useState, useEffect } from 'react';
// ✅ 1. Import BOTH API functions
import { fetchFilteredProducts, fetchProducts } from '../api/productApi';
import ProductCard from '../components/ProductCard';
import './css/ProductListPage.css';

const ProductListPage = ({
  title,
  defaultSortBy,
  defaultLimit = 8,
  showCategories = false,
  showPagination = true,
}) => {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [currentPage, setCurrentPage] = useState(1);
  const [totalPages, setTotalPages] = useState(0);

  const [categories, setCategories] = useState(['All']);
  const [isLoadingCategories, setIsLoadingCategories] = useState(false);
  const [selectedCategory, setSelectedCategory] = useState('All');

  useEffect(() => {
    if (!showCategories) return;

    const loadCategories = async () => {
      setIsLoadingCategories(true);
      try {
        const response = await fetchProducts();
        const allProducts = Array.isArray(response)
          ? response
          : response?.content || [];

        const uniqueCategories = [
          'All',
          ...new Set(allProducts.map((p) => p.category)),
        ];
        setCategories(uniqueCategories);
      } catch (error) {
        console.error('Failed to load categories:', error);
      } finally {
        setIsLoadingCategories(false);
      }
    };

    loadCategories();
  }, [showCategories]); 

  useEffect(() => {
    const loadProducts = async () => {
      try {
        setLoading(true);

        const filters = {
          page: currentPage,
          limit: defaultLimit,
          sort: defaultSortBy || 'title,asc',
        };

        if (selectedCategory !== 'All') {
          filters.categories = [selectedCategory];
        }

        const data = await fetchFilteredProducts(filters);

        if (data && data.content) {
          setProducts(data.content);
          setTotalPages(data.totalPages);
        } else {
          setProducts([]);
          setTotalPages(0);
        }
      } catch (error) {
        console.error('Failed to fetch products:', error);
      } finally {
        setLoading(false);
      }
    };

    loadProducts();
  }, [currentPage, selectedCategory, defaultSortBy, defaultLimit]); // Added selectedCategory

  const handlePageChange = (newPage) => {
    setCurrentPage(newPage);
  };

  const handleCategoryChange = (category) => {
    setSelectedCategory(category);
    setCurrentPage(1);
  };

  return (
    <div className="p-list-wrapper">
      <div className="p-list-header">
        <div className="p-list-title">
          <h2>New Arrivals</h2>
          <p>Shop online for new arrivals and get free shipping!</p>
        </div>

        {showCategories && (
          <div className="p-category-filters">
            {isLoadingCategories ? (
              <div className="p-loading-categories">Loading filters...</div>
            ) : (
              categories.map((category) => (
                <button
                  key={category}
                  onClick={() => handleCategoryChange(category)}
                  className={`p-category-button ${
                    selectedCategory === category ? 'active' : ''
                  }`}
                >
                  {category.toUpperCase()}
                </button>
              ))
            )}
          </div>
        )}
      </div>

      {loading ? (
        <div className="p-loading">Loading products...</div>
      ) : (
        <>
          <div className="p-product-grid">
            {products.length > 0 ? (
              products.map((product) => (
                <ProductCard key={product.id} product={product} />
              ))
            ) : (
              <p className="p-no-products-found">
                No products found for this category.
              </p>
            )}
          </div>

          {showPagination && totalPages > 1 && (
            <div className="p-pagination">
              <button
                onClick={() => handlePageChange(currentPage - 1)}
                disabled={currentPage === 1}
              >
                Prev
              </button>

              <span>
                Page {currentPage} of {totalPages}
              </span>

              <button
                onClick={() => handlePageChange(currentPage + 1)}
                disabled={currentPage === totalPages}
              >
                Next
              </button>
            </div>
          )}
        </>
      )}
    </div>
  );
};

export default ProductListPage;

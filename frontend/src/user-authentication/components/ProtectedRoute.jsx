import React, { useEffect } from 'react';
import { Navigate, useLocation, useNavigate, Outlet } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function ProtectedRoute({
  children,
  requireAdmin = false,
  requireCartItems = false
}) {


  const { user, token, cart, logout, isLoading } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();

  
  useEffect(() => {

  
    if (!isLoading && user && token) {
      const handlePopState = () => {
        const confirmLogout = window.confirm("Do you want to logout to go back?");
        if (confirmLogout) {
          logout();
          navigate('/login', { replace: true });
        } else {
          navigate(location.pathname, { replace: true });
        }
      };

      window.addEventListener('popstate', handlePopState);
      return () => {
        window.removeEventListener('popstate', handlePopState);
      };
    }
  }, [isLoading, user, token, logout, navigate, location.pathname]);


  
  if (isLoading) {
    return <div>Loading session...</div>;
  }

 
  if (!user || !token) {

    return <Navigate to="/login" replace state={{ from: location }} />;
  }

  if (requireAdmin && !user.isAdmin) {
    alert("You do not have permission to access this page.");
    return <Navigate to="/" replace />;
  }

  if (requireCartItems) {
    const stateCartItems = location.state?.cartItems;
    const hasValidCart =
      (Array.isArray(stateCartItems) && stateCartItems.length > 0) ||
      (Array.isArray(cart) && cart.length > 0);

    if (!hasValidCart) {
      alert("You must have items in your cart to proceed.");
      return <Navigate to="/cart" replace />;
    }
  }

  return children;
}

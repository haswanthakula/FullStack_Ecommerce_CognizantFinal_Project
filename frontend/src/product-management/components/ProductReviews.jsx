import React, { useState } from "react";
import { Star } from "lucide-react";
import toast from "react-hot-toast";

import { useAuth } from "../../user-authentication/context/AuthContext";
import { addProductReview } from "../api/productApi";
import "./css/ProductReviews.css";

const getInitials = (name) => {
  if (!name) return "?";
  const names = name.split(" ");
  return names
    .map((n) => n[0])
    .slice(0, 2)
    .join("")
    .toUpperCase();
};

const ProductReviews = ({ reviews: initialReviews, productId, canUserReview, onReviewAdded }) => {
  const [reviews, setReviews] = useState(initialReviews || []);
  const [rating, setRating] = useState(0);
  const [comment, setComment] = useState("");
  const [isSubmitting, setIsSubmitting] = useState(false);

  const [formError, setFormError] = useState(null);

  const { user, token } = useAuth();

  const handleSubmitReview = async (e) => {
    e.preventDefault();
    if (rating === 0 || comment.trim() === "") {
      toast.error("Please provide a rating and a comment.");
      return;
    }

    setIsSubmitting(true);
    setFormError(null);

    try {
      const reviewData = { rating, comment };
      const savedReview = await addProductReview(productId, reviewData, token);
      setReviews([savedReview, ...reviews]);

      if (typeof onReviewAdded === 'function') {
        try {
          onReviewAdded(savedReview);
        } catch (e) {
          console.error('onReviewAdded handler failed:', e);
        }
      }

      setRating(0);
      setComment("");
      toast.success("Review submitted successfully!");

    } catch (error) {
      const errorMessage = error.message || "Failed to submit review.";
      console.error("Failed to submit review:", error);
      toast.error(errorMessage);
      setFormError(errorMessage);
    } finally {
      setIsSubmitting(false);
    }
  };

  console.log(reviews);

  return (
    <div className="p-reviews-wrapper">
      <div className="p-review-form-container">
        {user && canUserReview && (
          <div className="p-review-form">
            <h3>Write a Review</h3>
            <p>Share your thoughts with other customers</p>
            <form onSubmit={handleSubmitReview}>
              <div className="p-form-group">
                <label>Your Rating:</label>
                <div className="p-star-rating-input">
                  {[...Array(5)].map((_, i) => {
                    const starValue = i + 1;
                    return (
                      <Star
                        key={starValue}
                        size={24}
                        className={
                          starValue <= rating ? "filled interactive" : "interactive"
                        }
                        onClick={() => !isSubmitting && setRating(starValue)}
                        onMouseEnter={() => !isSubmitting && setRating(starValue)}
                      />
                    );
                  })}
                </div>
              </div>
              <div className="p-form-group">
                <label htmlFor="comment">Your Review:</label>
                <textarea
                  id="comment"
                  value={comment}
                  onChange={(e) => setComment(e.target.value)}
                  placeholder="What did you like or dislike?"
                  rows={5}
                  disabled={isSubmitting}
                />
              </div>

              {formError && (
                <div className="p-review-form-error">{formError}</div>
              )}

              <button
                type="submit"
                className="p-btn-submit-review"
                disabled={isSubmitting}
              >
                {isSubmitting ? "Submitting..." : "Submit Review"}
              </button>
            </form>
          </div>
        )}

        {user && !canUserReview && (
          <div className="p-review-login-prompt">
            <h3>Write a Review</h3>
            <p>
              You have already submitted a review for this product or have not
              purchased it.
            </p>
          </div>
        )}

        {!user && (
          <div className="p-review-login-prompt">
            <h3>Write a Review</h3>
            <p>
              You must be <a href="/login">logged in</a> to post a review.
            </p>
          </div>
        )}
      </div>

      <div className="p-review-list-container">
        <h3>Customer Reviews</h3>
        {reviews.length === 0 ? (
          <p>No reviews yet. Be the first to review this product!</p>
        ) : (
          <div className="p-review-list">
            {reviews.map((review) => (
              <div key={review.reviewId} className="p-review-item">
                <div className="p-review-header">
                  <div className="p-review-avatar">
                    {getInitials(review.reviewerName)}
                  </div>
                  <div className="p-review-user-info">
                    <strong>{review.reviewerName || "Anonymous"}</strong>
                    <span className="p-review-date">

                      {new Date(review.reviewDate).toLocaleDateString()}
                    </span>
                  </div>
                  <div className="p-review-rating-display">
                    {[...Array(5)].map((_, i) => (
                      <Star
                        key={i}
                        size={16}
                        className={i < review.rating ? "filled" : ""}
                      />
                    ))}
                  </div>
                </div>
                <p className="p-review-comment">{review.comment}</p>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};

export default ProductReviews;

import { useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { errorMessage } from "../api/axios.js";
import { useAuth } from "../context/AuthContext.jsx";
import { useCart } from "../context/CartContext.jsx";
import { formatPrice } from "../utils/format.js";
import ProductImage from "./ProductImage.jsx";

export default function ProductCard({ product }) {
  const { user } = useAuth();
  const { addToCart } = useCart();
  const navigate = useNavigate();
  const location = useLocation();
  const [status, setStatus] = useState("idle"); // idle | adding | added
  const [error, setError] = useState("");

  const handleAdd = async () => {
    if (!user) return navigate("/login", { state: { from: location } });
    setError("");
    setStatus("adding");
    try {
      await addToCart(product.id, 1);
      setStatus("added");
      setTimeout(() => setStatus("idle"), 1500);
    } catch (err) {
      setError(errorMessage(err));
      setStatus("idle");
    }
  };

  const outOfStock = product.stock === 0;

  return (
    <div className="card product-card">
      <Link to={`/products/${product.id}`}>
        <ProductImage src={product.imageUrl} alt={product.name} className="product-img" />
      </Link>
      <div className="card-body">
        <span className="tag">{product.category}</span>
        <h3 className="product-name"><Link to={`/products/${product.id}`}>{product.name}</Link></h3>
        <p className="muted clamp">{product.description}</p>
        <div className="product-footer">
          <strong className="price">{formatPrice(product.price)}</strong>
          <button className="btn btn-primary btn-sm" onClick={handleAdd} disabled={outOfStock || status === "adding"}>
            {outOfStock ? "Out of stock" : status === "added" ? "Added ✓" : status === "adding" ? "Adding..." : "Add to cart"}
          </button>
        </div>
        {error && <p className="error-text">{error}</p>}
      </div>
    </div>
  );
}

import { useEffect, useState } from "react";
import { Link, useLocation, useNavigate, useParams } from "react-router-dom";
import api, { errorMessage } from "../api/axios.js";
import ProductImage from "../components/ProductImage.jsx";
import { useAuth } from "../context/AuthContext.jsx";
import { useCart } from "../context/CartContext.jsx";
import { formatPrice } from "../utils/format.js";

export default function ProductDetails() {
  const { id } = useParams();
  const { user } = useAuth();
  const { addToCart } = useCart();
  const navigate = useNavigate();
  const location = useLocation();
  const [product, setProduct] = useState(null);
  const [quantity, setQuantity] = useState(1);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    setLoading(true);
    api.get(`/products/${id}`)
      .then((r) => setProduct(r.data))
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false));
  }, [id]);

  const handleAdd = async () => {
    if (!user) return navigate("/login", { state: { from: location } });
    setError("");
    setMessage("");
    try {
      await addToCart(product.id, quantity);
      setMessage(`Added ${quantity} item(s) to your cart.`);
    } catch (err) {
      setError(errorMessage(err));
    }
  };

  if (loading) return <div className="container page muted">Loading...</div>;
  if (!product) {
    return (
      <div className="container page">
        <p className="alert alert-error">{error || "Product not found"}</p>
        <Link to="/products" className="link">← Back to products</Link>
      </div>
    );
  }

  return (
    <div className="container page">
      <Link to="/products" className="link">← Back to products</Link>
      <div className="details card mt">
        <ProductImage src={product.imageUrl} alt={product.name} className="details-img" />
        <div className="details-info">
          <span className="tag">{product.category}</span>
          <h1>{product.name}</h1>
          <p className="price big">{formatPrice(product.price)}</p>
          <p>{product.description}</p>
          <p className={product.stock > 0 ? "stock ok" : "stock out"}>
            {product.stock > 0 ? `In stock (${product.stock} available)` : "Out of stock"}
          </p>

          {product.stock > 0 && (
            <div className="qty-row">
              <div className="qty">
                <button onClick={() => setQuantity(Math.max(1, quantity - 1))} aria-label="Decrease">−</button>
                <span>{quantity}</span>
                <button onClick={() => setQuantity(Math.min(product.stock, quantity + 1))} aria-label="Increase">+</button>
              </div>
              <button className="btn btn-primary" onClick={handleAdd}>Add to cart</button>
            </div>
          )}
          {message && <p className="alert alert-success">{message} <Link to="/cart" className="link">View cart</Link></p>}
          {error && <p className="alert alert-error">{error}</p>}
        </div>
      </div>
    </div>
  );
}

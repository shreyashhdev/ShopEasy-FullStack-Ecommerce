import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { errorMessage } from "../api/axios.js";
import ProductImage from "../components/ProductImage.jsx";
import { useCart } from "../context/CartContext.jsx";
import { formatPrice } from "../utils/format.js";

export default function Cart() {
  const { cart, loading, updateQuantity, removeItem } = useCart();
  const [error, setError] = useState("");
  const navigate = useNavigate();

  const run = async (action) => {
    setError("");
    try {
      await action();
    } catch (err) {
      setError(errorMessage(err));
    }
  };

  if (loading && cart.items.length === 0) return <div className="container page muted">Loading cart...</div>;

  if (cart.items.length === 0) {
    return (
      <div className="container page center-text">
        <h1>Your cart is empty</h1>
        <p className="muted">Looks like you haven't added anything yet.</p>
        <Link to="/products" className="btn btn-primary mt">Browse products</Link>
      </div>
    );
  }

  return (
    <div className="container page">
      <h1 className="section-title">Shopping cart</h1>
      {error && <p className="alert alert-error">{error}</p>}
      <div className="cart-layout">
        <div className="cart-items">
          {cart.items.map((item) => (
            <div className="card cart-item" key={item.id}>
              <ProductImage src={item.product.imageUrl} alt={item.product.name} className="cart-img" />
              <div className="cart-info">
                <Link to={`/products/${item.product.id}`} className="cart-name">{item.product.name}</Link>
                <span className="muted">{formatPrice(item.product.price)} each</span>
                <div className="qty">
                  <button onClick={() => run(() => updateQuantity(item.id, item.quantity - 1))} disabled={item.quantity <= 1} aria-label="Decrease">−</button>
                  <span>{item.quantity}</span>
                  <button onClick={() => run(() => updateQuantity(item.id, item.quantity + 1))} disabled={item.quantity >= item.product.stock} aria-label="Increase">+</button>
                </div>
              </div>
              <div className="cart-right">
                <strong>{formatPrice(item.lineTotal)}</strong>
                <button className="link danger" onClick={() => run(() => removeItem(item.id))}>Remove</button>
              </div>
            </div>
          ))}
        </div>

        <aside className="card summary">
          <h3>Order summary</h3>
          <div className="summary-row"><span>Items</span><span>{cart.totalItems}</span></div>
          <div className="summary-row"><span>Shipping</span><span>Free</span></div>
          <div className="summary-row total"><span>Total</span><span>{formatPrice(cart.totalPrice)}</span></div>
          <button className="btn btn-primary btn-block" onClick={() => navigate("/checkout")}>Proceed to checkout</button>
        </aside>
      </div>
    </div>
  );
}

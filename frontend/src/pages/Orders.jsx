import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api, { errorMessage } from "../api/axios.js";
import { formatDate, formatPrice } from "../utils/format.js";

const STATUS_LABEL = { PAID: "Paid", CREATED: "Payment pending", FAILED: "Payment failed" };

export default function Orders() {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    api.get("/orders")
      .then((r) => setOrders(r.data))
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="container page muted">Loading orders...</div>;

  return (
    <div className="container page">
      <h1 className="section-title">My orders</h1>
      {error && <p className="alert alert-error">{error}</p>}
      {orders.length === 0 && !error && (
        <div className="center-text">
          <p className="muted">You haven't placed any orders yet.</p>
          <Link to="/products" className="btn btn-primary mt">Start shopping</Link>
        </div>
      )}
      {orders.map((o) => (
        <div className="card order mt" key={o.id}>
          <div className="row-between">
            <div>
              <strong>Order #{o.id}</strong>
              <div className="muted small">{formatDate(o.createdAt)}</div>
            </div>
            <span className={`status status-${o.status.toLowerCase()}`}>{STATUS_LABEL[o.status] || o.status}</span>
          </div>
          <ul className="order-items">
            {o.items.map((i, idx) => (
              <li key={idx}><span>{i.productName} × {i.quantity}</span><span>{formatPrice(i.unitPrice * i.quantity)}</span></li>
            ))}
          </ul>
          <div className="row-between">
            <span className="muted small">Ship to: {o.shippingName}, {o.shippingAddress}</span>
            <strong>{formatPrice(o.totalAmount)}</strong>
          </div>
        </div>
      ))}
    </div>
  );
}

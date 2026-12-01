import { useState } from "react";
import { Link } from "react-router-dom";
import api, { errorMessage } from "../api/axios.js";
import { useAuth } from "../context/AuthContext.jsx";
import { useCart } from "../context/CartContext.jsx";
import { formatPrice } from "../utils/format.js";

/** Loads Razorpay's checkout.js once. */
const loadRazorpay = () =>
  new Promise((resolve) => {
    if (window.Razorpay) return resolve(true);
    const script = document.createElement("script");
    script.src = "https://checkout.razorpay.com/v1/checkout.js";
    script.onload = () => resolve(true);
    script.onerror = () => resolve(false);
    document.body.appendChild(script);
  });

export default function Checkout() {
  const { user } = useAuth();
  const { cart, refresh } = useCart();
  const [form, setForm] = useState({ name: user?.name || "", phone: "", address: "" });
  const [paying, setPaying] = useState(false);
  const [error, setError] = useState("");
  const [paidOrder, setPaidOrder] = useState(null);

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handlePay = async (e) => {
    e.preventDefault();
    setError("");
    if (!/^[0-9]{10}$/.test(form.phone)) return setError("Enter a valid 10-digit phone number");
    setPaying(true);

    try {
      const loaded = await loadRazorpay();
      if (!loaded) throw new Error("Could not load Razorpay. Check your internet connection.");

      // 1) Backend saves the order and creates a Razorpay order.
      const { data: co } = await api.post("/orders/checkout", form);

      // 2) Open the Razorpay popup.
      const rzp = new window.Razorpay({
        key: co.keyId, // PUBLIC key id (the secret stays on the server)
        amount: co.amount,
        currency: co.currency,
        name: "ShopEasy",
        description: `Order #${co.orderId}`,
        order_id: co.razorpayOrderId,
        prefill: { name: co.customerName, email: co.customerEmail, contact: form.phone },
        theme: { color: "#4f46e5" },

        // 3) Success: send the 3 values to our backend, which verifies the signature.
        handler: async (response) => {
          try {
            const { data } = await api.post("/orders/verify", {
              orderId: co.orderId,
              razorpayOrderId: response.razorpay_order_id,
              razorpayPaymentId: response.razorpay_payment_id,
              razorpaySignature: response.razorpay_signature,
            });
            await refresh();
            setPaidOrder(data);
          } catch (err) {
            setError(errorMessage(err));
          } finally {
            setPaying(false);
          }
        },
        modal: { ondismiss: () => setPaying(false) },
      });

      // Failed attempt (e.g. card declined). The popup stays open so the user may retry.
      rzp.on("payment.failed", async (response) => {
        setError(response.error?.description || "Payment failed. Please try again.");
        try {
          await api.post("/orders/failure", {
            orderId: co.orderId,
            razorpayPaymentId: response.error?.metadata?.payment_id,
            reason: response.error?.description,
          });
        } catch {
          /* recording the failure is best-effort */
        }
      });

      rzp.open();
    } catch (err) {
      setError(errorMessage(err));
      setPaying(false);
    }
  };

  if (paidOrder) {
    return (
      <div className="container page">
        <div className="card form-card center-text">
          <div className="success-icon">✓</div>
          <h2>Payment successful!</h2>
          <p className="muted">Order #{paidOrder.id} · {formatPrice(paidOrder.totalAmount)}</p>
          <p>Thank you for shopping with us. We'll ship to <strong>{paidOrder.shippingName}</strong> soon.</p>
          <div className="row-center mt">
            <Link to="/orders" className="btn btn-primary">View my orders</Link>
            <Link to="/products" className="btn btn-outline">Continue shopping</Link>
          </div>
        </div>
      </div>
    );
  }

  if (cart.items.length === 0) {
    return (
      <div className="container page center-text">
        <h1>Nothing to check out</h1>
        <p className="muted">Your cart is empty.</p>
        <Link to="/products" className="btn btn-primary mt">Browse products</Link>
      </div>
    );
  }

  return (
    <div className="container page">
      <h1 className="section-title">Checkout</h1>
      <div className="cart-layout">
        <form className="card checkout-form" onSubmit={handlePay}>
          <h3>Shipping details</h3>
          {error && <p className="alert alert-error">{error}</p>}
          <label>Full name
            <input name="name" value={form.name} onChange={onChange} required />
          </label>
          <label>Phone (10 digits)
            <input name="phone" value={form.phone} onChange={onChange} required inputMode="numeric" maxLength={10} />
          </label>
          <label>Delivery address
            <textarea name="address" rows="4" value={form.address} onChange={onChange} required />
          </label>
          <button className="btn btn-primary btn-block" disabled={paying}>
            {paying ? "Processing..." : `Pay ${formatPrice(cart.totalPrice)} with Razorpay`}
          </button>
          <p className="muted small">Test mode: no real money is charged.</p>
        </form>

        <aside className="card summary">
          <h3>Order summary</h3>
          {cart.items.map((i) => (
            <div className="summary-row" key={i.id}>
              <span>{i.product.name} × {i.quantity}</span>
              <span>{formatPrice(i.lineTotal)}</span>
            </div>
          ))}
          <div className="summary-row total"><span>Total</span><span>{formatPrice(cart.totalPrice)}</span></div>
        </aside>
      </div>
    </div>
  );
}

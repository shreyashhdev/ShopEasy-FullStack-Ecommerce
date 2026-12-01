import { useEffect, useState } from "react";
import api, { errorMessage } from "../api/axios.js";
import ProductImage from "../components/ProductImage.jsx";
import { formatPrice } from "../utils/format.js";

const EMPTY = { name: "", description: "", price: "", imageUrl: "", category: "", stock: "" };

export default function AdminProducts() {
  const [products, setProducts] = useState([]);
  const [form, setForm] = useState(EMPTY);
  const [editingId, setEditingId] = useState(null);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  const load = () => api.get("/products").then((r) => setProducts(r.data));

  useEffect(() => {
    load().catch((e) => setError(errorMessage(e)));
  }, []);

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const onSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setMessage("");
    const payload = { ...form, price: Number(form.price), stock: Number(form.stock) };
    try {
      if (editingId) await api.put(`/products/${editingId}`, payload);
      else await api.post("/products", payload);
      setMessage(editingId ? "Product updated." : "Product added.");
      setForm(EMPTY);
      setEditingId(null);
      await load();
    } catch (err) {
      setError(errorMessage(err));
    }
  };

  const startEdit = (p) => {
    setEditingId(p.id);
    setForm({ name: p.name, description: p.description || "", price: p.price, imageUrl: p.imageUrl || "", category: p.category, stock: p.stock });
    setMessage("");
    window.scrollTo({ top: 0, behavior: "smooth" });
  };

  const cancelEdit = () => {
    setEditingId(null);
    setForm(EMPTY);
  };

  const remove = async (p) => {
    if (!window.confirm(`Delete "${p.name}"? This also removes it from all carts.`)) return;
    setError("");
    try {
      await api.delete(`/products/${p.id}`);
      setMessage("Product deleted.");
      await load();
    } catch (err) {
      setError(errorMessage(err));
    }
  };

  return (
    <div className="container page">
      <h1 className="section-title">Manage products</h1>

      <form className="card admin-form" onSubmit={onSubmit}>
        <h3>{editingId ? `Edit product #${editingId}` : "Add a new product"}</h3>
        {error && <p className="alert alert-error">{error}</p>}
        {message && <p className="alert alert-success">{message}</p>}
        <div className="admin-grid">
          <label>Name<input name="name" value={form.name} onChange={onChange} required /></label>
          <label>Category<input name="category" value={form.category} onChange={onChange} required /></label>
          <label>Price (₹)<input name="price" type="number" step="0.01" min="0.01" value={form.price} onChange={onChange} required /></label>
          <label>Stock<input name="stock" type="number" min="0" value={form.stock} onChange={onChange} required /></label>
        </div>
        <label>Image URL<input name="imageUrl" value={form.imageUrl} onChange={onChange} placeholder="https://..." /></label>
        <label>Description<textarea name="description" rows="3" value={form.description} onChange={onChange} /></label>
        <div className="row-center">
          <button className="btn btn-primary">{editingId ? "Save changes" : "Add product"}</button>
          {editingId && <button type="button" className="btn btn-outline" onClick={cancelEdit}>Cancel</button>}
        </div>
      </form>

      <div className="card table-wrap mt">
        <table>
          <thead>
            <tr><th></th><th>Name</th><th>Category</th><th>Price</th><th>Stock</th><th></th></tr>
          </thead>
          <tbody>
            {products.map((p) => (
              <tr key={p.id}>
                <td><ProductImage src={p.imageUrl} alt={p.name} className="thumb" /></td>
                <td>{p.name}</td>
                <td>{p.category}</td>
                <td>{formatPrice(p.price)}</td>
                <td>{p.stock}</td>
                <td className="actions">
                  <button className="link" onClick={() => startEdit(p)}>Edit</button>
                  <button className="link danger" onClick={() => remove(p)}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

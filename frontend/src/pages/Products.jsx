import { useEffect, useState } from "react";
import { useSearchParams } from "react-router-dom";
import api, { errorMessage } from "../api/axios.js";
import ProductCard from "../components/ProductCard.jsx";

const readParams = (p) => ({
  search: p.get("search") || "",
  category: p.get("category") || "",
  minPrice: p.get("minPrice") || "",
  maxPrice: p.get("maxPrice") || "",
  sort: p.get("sort") || "",
});

export default function Products() {
  // The filters live in the URL (?search=...&category=...) so pages can be bookmarked/shared.
  const [params, setParams] = useSearchParams();
  const [form, setForm] = useState(readParams(params));
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    api.get("/products/categories").then((r) => setCategories(r.data)).catch(() => {});
  }, []);

  useEffect(() => {
    setForm(readParams(params));
    setLoading(true);
    setError("");
    api
      .get("/products", { params: Object.fromEntries(params) })
      .then((r) => setProducts(r.data))
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false));
  }, [params]);

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const applyFilters = (e) => {
    e.preventDefault();
    const clean = Object.fromEntries(Object.entries(form).filter(([, v]) => v !== ""));
    setParams(clean);
  };

  const clearFilters = () => setParams({});

  return (
    <div className="container page">
      <h1 className="section-title">All products</h1>

      <form className="filters card" onSubmit={applyFilters}>
        <input name="search" placeholder="Search by name or description" value={form.search} onChange={onChange} />
        <select name="category" value={form.category} onChange={onChange}>
          <option value="">All categories</option>
          {categories.map((c) => <option key={c} value={c}>{c}</option>)}
        </select>
        <input name="minPrice" type="number" min="0" placeholder="Min ₹" value={form.minPrice} onChange={onChange} />
        <input name="maxPrice" type="number" min="0" placeholder="Max ₹" value={form.maxPrice} onChange={onChange} />
        <select name="sort" value={form.sort} onChange={onChange}>
          <option value="">Newest first</option>
          <option value="price_asc">Price: low to high</option>
          <option value="price_desc">Price: high to low</option>
        </select>
        <button className="btn btn-primary" type="submit">Apply</button>
        <button className="btn btn-outline" type="button" onClick={clearFilters}>Clear</button>
      </form>

      {error && <p className="alert alert-error">{error}</p>}
      {loading ? (
        <p className="muted center-text mt">Loading products...</p>
      ) : products.length === 0 && !error ? (
        <p className="muted center-text mt">No products match your filters.</p>
      ) : (
        <div className="grid mt">
          {products.map((p) => <ProductCard key={p.id} product={p} />)}
        </div>
      )}
    </div>
  );
}

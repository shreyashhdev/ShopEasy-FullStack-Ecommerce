import { FALLBACK_IMAGE } from "../utils/format.js";

/** <img> that shows a grey placeholder if the image URL is broken. */
export default function ProductImage({ src, alt, className = "" }) {
  return (
    <img
      className={className}
      src={src || FALLBACK_IMAGE}
      alt={alt}
      loading="lazy"
      onError={(e) => {
        e.currentTarget.onerror = null; // avoid an infinite loop
        e.currentTarget.src = FALLBACK_IMAGE;
      }}
    />
  );
}

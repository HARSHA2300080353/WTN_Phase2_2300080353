const productImages = {
  "ELEC-001": "/images/products/samsung-galaxy-s24.jpg",

  "ELEC-002": "/images/products/dell-inspiron-15.jpg",

  "ELEC-003": "/images/products/boat-rockerz-450.jpg",

  "FASH-001": "/images/products/nike-revolution-7.jpg",

  "HOME-001": "/images/products/philips-mixer-grinder.jpg",
};

export function getProductImage(product) {
  if (!product) {
    return "";
  }

  const imageUrl = product.imageUrl?.trim();

  if (imageUrl) {
    return imageUrl;
  }

  return productImages[product.sku] || "";
}
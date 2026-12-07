import {
  calculateDelivery,
  DELIVERY_FEE,
  formatCep,
  formatCurrency,
  formatPhone,
  isValidEmail,
  productImage,
} from "@/lib/shop-data";

describe("shop data helpers", () => {
  it("charges delivery below the free-delivery threshold and waives it at the threshold", () => {
    expect(calculateDelivery(119.99)).toBe(DELIVERY_FEE);
    expect(calculateDelivery(120)).toBe(0);
    expect(calculateDelivery(150)).toBe(0);
  });

  it("formats Brazilian currency", () => {
    expect(formatCurrency(12.5)).toContain("12,50");
    expect(formatCurrency(12.5)).toContain("R$");
  });

  it.each([
    ["  pessoa@example.com ", true],
    ["pessoa@exemplo.com.br", true],
    ["pessoa@", false],
    ["pessoa@exemplo.c", false],
    ["pessoa exemplo.com", false],
  ])("validates email %s", (email, valid) => {
    expect(isValidEmail(email)).toBe(valid);
  });

  it("formats CEP digits and limits the value to eight digits", () => {
    expect(formatCep("01001-000")).toBe("01001-000");
    expect(formatCep("01001")).toBe("01001");
    expect(formatCep("01001-000999")).toBe("01001-000");
  });

  it("formats phone numbers with DDD and caps them at eleven digits", () => {
    expect(formatPhone("11999990000")).toBe("(11) 99999-0000");
    expect(formatPhone("(11) 3333-4444")).toBe("(11) 3333-4444");
    expect(formatPhone("11999990000123")).toBe("(11) 99999-0000");
  });

  it("rewrites GitHub blob image URLs to raw image URLs", () => {
    expect(productImage("https://github.com/acme/shop/blob/main/cupcake.png"))
      .toBe("https://raw.githubusercontent.com/acme/shop/main/cupcake.png");
  });

  it("preserves local and absolute image URLs and builds Unsplash URLs for photo IDs", () => {
    expect(productImage("/cupcake.png")).toBe("/cupcake.png");
    expect(productImage("https://cdn.example.com/cupcake.png")).toBe("https://cdn.example.com/cupcake.png");
    expect(productImage("photo-123")).toBe(
      "https://images.unsplash.com/photo-123?auto=format&fit=crop&w=900&q=85",
    );
  });
});

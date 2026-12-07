import { act, cleanup, renderHook, waitFor } from "@testing-library/react";
import type { PropsWithChildren } from "react";
import { afterEach, beforeEach, describe, expect, it, jest } from "@jest/globals";
import { ShopProvider, useShop } from "@/lib/shop-store";

const productPayload = [{
  idProduto: "product-1",
  nome: "Brigadeiro Supremo",
  descricao: "Cupcake de chocolate",
  preco: "12.50",
  disponivel: true,
}];

const loginPayload = {
  token: "test-session-token",
  usuario: {
    idUsuario: "user-1",
    nome: "Cliente Teste",
    email: "cliente@example.com",
    telefone: "11999990000",
    perfil: "CLIENTE",
  },
};

const jsonResponse = (body: unknown, status = 200): Response =>
  ({
    ok: status >= 200 && status < 300,
    status,
    text: async () => body === null ? "" : JSON.stringify(body),
  }) as Response;

const fetchMock = jest.fn<typeof fetch>();
const originalFetch = globalThis.fetch;
const wrapper = ({ children }: PropsWithChildren) => <ShopProvider>{children}</ShopProvider>;

beforeEach(() => {
  localStorage.clear();
  sessionStorage.clear();
  fetchMock.mockReset();
  fetchMock.mockImplementation(async (input) => {
    if (String(input) === "/api/produtos") return jsonResponse(productPayload);
    if (String(input) === "/api/auth/login") return jsonResponse(loginPayload);
    return jsonResponse({});
  });
  globalThis.fetch = fetchMock;
});

afterEach(() => {
  cleanup();
  globalThis.fetch = originalFetch;
});

async function renderShop() {
  const hook = renderHook(() => useShop(), { wrapper });
  await waitFor(() => expect(hook.result.current.catalogLoading).toBe(false));
  return hook;
}

describe("ShopProvider", () => {
  it("normalizes login email and keeps the token in session storage", async () => {
    const { result } = await renderShop();

    await act(async () => {
      await result.current.login(" Cliente@Example.com ", "secret");
    });

    expect(fetchMock).toHaveBeenCalledWith(
      "/api/auth/login",
      expect.objectContaining({
        method: "POST",
        body: JSON.stringify({ email: "cliente@example.com", senha: "secret" }),
      }),
    );
    expect(result.current.currentUser).toMatchObject({
      id: "user-1",
      role: "CUSTOMER",
      token: "test-session-token",
    });
    expect(sessionStorage.getItem("doce-miolo-session-token-v1")).toBe("test-session-token");
    expect(localStorage.getItem("doce-miolo-store-v1")).not.toContain("test-session-token");
  });

  it("updates and removes cart quantities for an authenticated customer", async () => {
    const { result } = await renderShop();
    await act(async () => {
      await result.current.login("cliente@example.com", "secret");
    });

    act(() => result.current.addToCart("product-1", 2));
    act(() => result.current.addToCart("product-1", 3));
    expect(result.current.cart).toEqual([{ productId: "product-1", quantity: 5 }]);

    act(() => result.current.setCartQuantity("product-1", 1));
    expect(result.current.cart).toEqual([{ productId: "product-1", quantity: 1 }]);

    act(() => result.current.removeFromCart("product-1"));
    expect(result.current.cart).toEqual([]);
  });

  it("rejects adding unavailable products", async () => {
    fetchMock.mockImplementation(async (input) => {
      if (String(input) === "/api/produtos") {
        return jsonResponse([{ ...productPayload[0], disponivel: false }]);
      }
      if (String(input) === "/api/auth/login") return jsonResponse(loginPayload);
      return jsonResponse({});
    });
    const { result } = await renderShop();
    await act(async () => {
      await result.current.login("cliente@example.com", "secret");
    });

    expect(() => result.current.addToCart("product-1", 1))
      .toThrow("Este produto não está disponível no momento.");
  });

  it("does not allow checkout without an authenticated user", async () => {
    const { result } = await renderShop();

    await expect(
      act(async () => result.current.createOrder("Dinheiro", null)),
    ).rejects.toThrow("Entre na sua conta antes de confirmar o pedido.");
    expect(fetchMock).toHaveBeenCalledTimes(1);
  });

  it("surfaces malformed persisted store data instead of accepting it", async () => {
    localStorage.setItem("doce-miolo-store-v1", JSON.stringify({ users: "invalid" }));

    const { result } = await renderShop();

    expect(result.current.storageError).toContain("Os dados locais da loja estão inválidos.");
  });
});

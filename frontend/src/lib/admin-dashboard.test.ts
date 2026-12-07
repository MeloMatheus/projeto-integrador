import { afterEach, beforeEach, describe, expect, it, jest } from "@jest/globals";
import { adminDashboardService } from "@/lib/admin-dashboard";

const dashboardPayload = () => ({
  usuariosAtivos: 12,
  produtosAtivos: 8,
  cuponsAtivos: 3,
  pedidosPendentes: 2,
  totalPedidos: 30,
  faturamentoConfirmado: 1250.5,
  periodo: "ULTIMOS_7_DIAS",
  dataInicio: "2026-11-29",
  dataFim: "2026-12-05",
  faturamentoRecebido: "100.50",
  pedidosNoPeriodo: 4,
  ticketMedioRecebido: 25.125,
  faturamentoPorDia: [{ data: "2026-12-05", faturamento: "100.50" }],
  pedidosPorStatus: [
    { status: "PENDENTE_PAGAMENTO", quantidade: "2" },
    { status: "EM_PREPARACAO", quantidade: 1 },
    { status: "PAGO", quantidade: 3 },
  ],
  ultimosPedidos: [{
    idPedido: "order-1",
    numeroPedido: "CP-001",
    status: "PENDENTE_PAGAMENTO",
    dataPedido: "2026-12-05T12:00:00",
    valorTotal: 25.125,
  }],
});

const jsonResponse = (body: unknown, status = 200): Response =>
  ({
    ok: status >= 200 && status < 300,
    status,
    text: async () => JSON.stringify(body),
  }) as Response;

const fetchMock = jest.fn<typeof fetch>();
const originalFetch = globalThis.fetch;

beforeEach(() => {
  fetchMock.mockReset();
  globalThis.fetch = fetchMock;
});

afterEach(() => {
  globalThis.fetch = originalFetch;
});

describe("adminDashboardService.getSummary", () => {
  it("maps dashboard data, status names, and numeric strings from the API", async () => {
    fetchMock.mockResolvedValue(jsonResponse(dashboardPayload()));

    const summary = await adminDashboardService.getSummary({ period: "7days" }, "test-token");

    expect(fetchMock).toHaveBeenCalledWith(
      "/api/admin/dashboard?periodo=ULTIMOS_7_DIAS",
      expect.objectContaining({
        headers: { Authorization: "Bearer test-token" },
        cache: "no-store",
      }),
    );
    expect(summary).toMatchObject({
      activeUsers: 12,
      revenue: 100.5,
      averageOrder: 25.125,
      statuses: {
        PENDENTE: 2,
        EM_PROCESSAMENTO: 1,
        PAGO: 3,
        ENVIADO: 0,
        CONCLUIDO: 0,
        CANCELADO: 0,
      },
      recentOrders: [{ id: "order-1", status: "PENDENTE", total: 25.125 }],
      dailyRevenue: [{ date: "2026-12-05", revenue: 100.5 }],
    });
  });

  it("requires both dates for a custom period without making a request", async () => {
    await expect(
      adminDashboardService.getSummary({ period: "custom", startDate: "2026-12-01" }, "token"),
    ).rejects.toThrow("Selecione a data inicial e a data final do período.");
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it("surfaces API errors from the response body", async () => {
    fetchMock.mockResolvedValue(jsonResponse({ detail: "Acesso negado." }, 403));

    await expect(
      adminDashboardService.getSummary({ period: "today" }, "token"),
    ).rejects.toThrow("Acesso negado.");
  });

  it("rejects unknown order statuses instead of silently mapping them", async () => {
    const payload = dashboardPayload();
    payload.pedidosPorStatus = [{ status: "STATUS_DESCONHECIDO", quantidade: 1 }];
    fetchMock.mockResolvedValue(jsonResponse(payload));

    await expect(
      adminDashboardService.getSummary({ period: "today" }, "token"),
    ).rejects.toThrow("A API retornou um status de pedido desconhecido: STATUS_DESCONHECIDO.");
  });

  it("sends order status changes using backend status names and encoded IDs", async () => {
    fetchMock.mockResolvedValue(jsonResponse(null, 204));

    await adminDashboardService.updateOrderStatus("order/1", "EM_PROCESSAMENTO", "admin-token");

    expect(fetchMock).toHaveBeenCalledWith(
      "/api/pedidos/admin/order%2F1/status",
      expect.objectContaining({
        method: "PUT",
        headers: {
          Authorization: "Bearer admin-token",
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ status: "EM_PREPARACAO" }),
      }),
    );
  });

  it("surfaces errors when changing order status fails", async () => {
    fetchMock.mockResolvedValue(jsonResponse({ message: "Transição inválida." }, 409));

    await expect(
      adminDashboardService.updateOrderStatus("order-1", "PAGO", "admin-token"),
    ).rejects.toThrow("Transição inválida.");
  });
});

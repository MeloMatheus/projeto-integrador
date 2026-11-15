import { forwardBackendRequest } from "@/app/api/_lib/forward-backend";

export async function GET(request: Request) {
  const cep = new URL(request.url).searchParams.get("cep") ?? "";
  if (!/^\d{5}-?\d{3}$/.test(cep)) {
    return Response.json({ message: "Informe um CEP válido." }, { status: 400 });
  }

  const normalizedCep = cep.replace(/\D/g, "");
  return forwardBackendRequest(
    request,
    `/api/enderecos/buscar?cep=${normalizedCep}`,
  );
}

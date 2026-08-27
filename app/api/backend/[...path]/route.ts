const DEFAULT_BACKEND_URL = "http://localhost:8080";

async function forward(request: Request, context: { params: Promise<{ path: string[] }> }) {
  const { path } = await context.params;
  const backendUrl = (process.env.PATHFINDER_BACKEND_URL || DEFAULT_BACKEND_URL).replace(/\/$/, "");
  const query = new URL(request.url).search;
  const authorization = request.headers.get("authorization");
  const headers: Record<string, string> = { "Content-Type": request.headers.get("content-type") || "application/json" };
  if (authorization) headers.Authorization = authorization;

  try {
    const response = await fetch(`${backendUrl}/api/${path.join("/")}${query}`, {
      method: request.method,
      headers,
      body: request.method === "GET" || request.method === "HEAD" ? undefined : await request.text(),
      cache: "no-store",
    });
    return new Response(await response.text(), {
      status: response.status,
      headers: { "Content-Type": response.headers.get("content-type") || "application/json" },
    });
  } catch {
    return Response.json({ message: "The PathFinder backend is unavailable on port 8080." }, { status: 503 });
  }
}

export const GET = forward;
export const POST = forward;
export const PUT = forward;
export const PATCH = forward;
export const DELETE = forward;

const DEFAULT_BACKEND_URL = "http://localhost:8080";

export async function proxyAuthRequest(request: Request, action: string) {
  const backendUrl = (process.env.PATHFINDER_BACKEND_URL || DEFAULT_BACKEND_URL).replace(/\/$/, "");

  try {
    const response = await fetch(`${backendUrl}/api/auth/${action}`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: await request.text(),
      cache: "no-store",
    });

    return new Response(await response.text(), {
      status: response.status,
      headers: { "Content-Type": response.headers.get("Content-Type") || "application/json" },
    });
  } catch {
    return Response.json(
      { message: "The PathFinder backend is unavailable. Start it on port 8080 or configure PATHFINDER_BACKEND_URL." },
      { status: 503 },
    );
  }
}

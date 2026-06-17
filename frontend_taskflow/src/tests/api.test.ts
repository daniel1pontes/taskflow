import { describe, it, expect, vi } from "vitest";
import { apiRequest } from "../lib/api";

global.fetch = vi.fn();

describe("apiRequest helper", () => {
  it("makes a correct API call and returns data", async () => {
    const mockData = { id: 1, name: "Test User" };
    (fetch as any).mockResolvedValueOnce({
      ok: true,
      json: async () => mockData,
    });

    const result = await apiRequest("/users/me");
    expect(result).toEqual(mockData);
    expect(fetch).toHaveBeenCalledWith("http://localhost:8080/api/users/me", expect.any(Object));
  });
});

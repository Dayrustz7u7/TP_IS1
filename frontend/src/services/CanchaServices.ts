import { useQuery } from "@tanstack/react-query";
import { BASE_API_URL } from "@/config/app-query-client";
import { CanchaListResponseSchema, type Cancha } from "@/models/Cancha";
import { useToken } from "@/services/TokenContext";

export function useCanchas(zona?: string) {
  const [tokenState] = useToken();
  
  return useQuery({
    queryKey: ["canchas", zona],
    queryFn: async (): Promise<Cancha[]> => {
      const url = new URL(`${BASE_API_URL}/canchas`);
      if (zona) {
        url.searchParams.append("zona", zona);
      }

      const headers: HeadersInit = {
        Accept: "application/json",
      };

      if (tokenState.state === "LOGGED_IN") {
        headers.Authorization = `Bearer ${tokenState.accessToken}`;
      }

      const response = await fetch(url.toString(), { headers });

      if (response.ok) {
        const data = await response.json();
        return CanchaListResponseSchema.parse(data);
      } else {
        throw new Error(`Failed with status ${response.status}: ${await response.text()}`);
      }
    },
    enabled: true,
  });
}

import { z } from "zod";

export const CanchaSchema = z.object({
  id: z.number(),
  nombre: z.string(),
  zona: z.string(),
  tipoCesped: z.string(),
  techada: z.boolean(),
  ubicacion: z.string(),
  foto: z.string().optional(),
});

export type Cancha = z.infer<typeof CanchaSchema>;

export const CanchaListResponseSchema = z.array(CanchaSchema);
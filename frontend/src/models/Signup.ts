import { z } from "zod";

export const SignupRequestSchema = z.object({
  username: z.string().min(1, "El nombre de usuario es obligatorio"),
  password: z.string().min(6, "La contraseña debe tener al menos 6 caracteres"),
  email: z.string().email("Email inválido"),
  surname: z.string().min(1, "El apellido es obligatorio"),
  genre: z.string().min(1, "El género es obligatorio"),
  zone: z.string().min(1, "La zona es obligatoria"),
  age: z.string().min(1, "La edad es obligatoria"),
  picture: z.string().min(1, "La URL de la foto es obligatoria"),
});

export type SignupRequest = z.infer<typeof SignupRequestSchema>;
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { useAppForm } from "@/config/use-app-form";
import { SignupRequestSchema } from "@/models/Signup";
import { useSignup } from "@/services/UserServices";

export const SignupScreen = () => {
  const { mutate, error, isSuccess } = useSignup();

  const formData = useAppForm({
    defaultValues: {
      username: "",
      password: "",
      email: "",
      surname: "",
      genre: "",
      zone: "",
      age: "",
      picture: "",
    },
    validators: {
      onChange: SignupRequestSchema,
    },
    onSubmit: async ({ value }) => mutate(value),
  });

  if (isSuccess) {
    return (
      <CommonLayout>
        <h1>¡Registro Exitoso!</h1>
        <p>Tu cuenta ha sido creada. Revisa tu email para verificar tu cuenta.</p>
      </CommonLayout>
    );
  }

  return (
    <CommonLayout>
      <h1>Registrarse</h1>
      <formData.AppForm>
        <formData.FormContainer extraError={error}>
          <formData.AppField name="username" children={(field) => <field.TextField label="Nombre de usuario" />} />
          <formData.AppField name="password" children={(field) => <field.PasswordField label="Contraseña" />} />
          <formData.AppField name="email" children={(field) => <field.EmailField label="Email" />} />
          <formData.AppField name="surname" children={(field) => <field.TextField label="Apellido" />} />
          <formData.AppField 
            name="genre" 
            children={(field) => <field.SelectField label="Género" options={["Masculino", "Femenino", "Otro"]} />} 
          />
          <formData.AppField 
            name="zone" 
            children={(field) => <field.SelectField label="Zona" options={["Norte", "Sur", "Este", "Oeste", "Centro", "Palermo", "Villa Crespo", "San Telmo"]} />} 
          />
          <formData.AppField name="age" children={(field) => <field.TextField label="Edad" />} />
          <formData.AppField name="picture" children={(field) => <field.TextField label="URL de Foto" />} />
        </formData.FormContainer>
      </formData.AppForm>
    </CommonLayout>
  );
};
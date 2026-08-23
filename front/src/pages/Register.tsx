import { useState } from "react";
import type { FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Bike, Mail, User } from "lucide-react";
import { PasswordInput } from "@/components/auth/PasswordInput";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { getApiErrorMessage } from "@/lib/api-error";
import { login, register } from "@/services/authService";

export function Register() {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const formData = new FormData(event.currentTarget);
    const email = String(formData.get("email") || "");
    const password = String(formData.get("password") || "");

    try {
      setLoading(true);
      setErrorMessage(null);

      await register({
        name: String(formData.get("name") || ""),
        email,
        password,
      });

      await login({ email, password });
      navigate("/dashboard", { replace: true });
    } catch (error) {
      setErrorMessage(
        getApiErrorMessage(error, "Não foi possível cadastrar o usuário."),
      );
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="dark min-h-screen bg-background text-foreground">
      <div className="grid min-h-screen grid-cols-1 lg:grid-cols-[1.05fr_0.95fr]">
        <section className="hidden border-r border-border bg-card lg:flex lg:flex-col lg:justify-between lg:p-10">
          <div className="flex items-center gap-4">
            <div className="flex h-16 w-16 items-center justify-center rounded-lg bg-orange-500 text-white">
              <Bike className="h-9 w-9" />
            </div>

            <div>
              <p className="text-3xl font-bold tracking-tight">
                <span className="text-orange-500">Moto</span>
                <span className="text-foreground">Stock</span>
              </p>

              <p className="mt-1 text-sm uppercase tracking-wider text-muted-foreground">
                Sistema de gestão
              </p>
            </div>
          </div>

          <div className="max-w-xl space-y-5">
            <p className="text-4xl font-semibold leading-tight">
              Crie seu acesso e comece a organizar a operação.
            </p>
            <p className="text-base text-muted-foreground">
              O cadastro usa o endpoint público do backend e entra no sistema
              com JWT logo em seguida.
            </p>
          </div>

          <p className="text-sm text-muted-foreground">
            Novas contas públicas entram como funcionário.
          </p>
        </section>

        <section className="flex items-center justify-center p-6">
          <form className="w-full max-w-sm space-y-6" onSubmit={handleSubmit}>
            <div className="space-y-2">
              <div className="flex h-12 w-12 items-center justify-center rounded-md bg-orange-500 text-white lg:hidden">
                <Bike className="h-6 w-6" />
              </div>
              <h1 className="text-2xl font-semibold tracking-tight">
                Criar conta no MotoStock
              </h1>
              <p className="text-sm text-muted-foreground">
                Cadastre um usuário para acessar o sistema.
              </p>
            </div>

            {errorMessage && (
              <div className="rounded-md border border-red-500/40 bg-red-500/10 px-3 py-2 text-sm text-red-200">
                {errorMessage}
              </div>
            )}

            <div className="space-y-4">
              <div className="space-y-1.5">
                <Label htmlFor="name">Nome</Label>
                <div className="relative">
                  <User className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-muted-foreground" />
                  <Input
                    id="name"
                    name="name"
                    className="pl-9"
                    autoComplete="name"
                    required
                  />
                </div>
              </div>

              <div className="space-y-1.5">
                <Label htmlFor="email">E-mail</Label>
                <div className="relative">
                  <Mail className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-muted-foreground" />
                  <Input
                    id="email"
                    name="email"
                    type="email"
                    className="pl-9"
                    autoComplete="email"
                    required
                  />
                </div>
              </div>

              <div className="space-y-1.5">
                <Label htmlFor="password">Senha</Label>
                <PasswordInput
                  autoComplete="new-password"
                  id="password"
                  name="password"
                  required
                />
              </div>
            </div>

            <Button
              className="w-full bg-orange-500 hover:bg-orange-600"
              disabled={loading}
              type="submit"
            >
              {loading ? "Cadastrando..." : "Cadastrar e entrar"}
            </Button>

            <p className="text-center text-sm text-muted-foreground">
              Já tem uma conta?{" "}
              <Link
                className="font-medium text-orange-400 hover:text-orange-300"
                to="/login"
              >
                Entrar
              </Link>
            </p>
          </form>
        </section>
      </div>
    </main>
  );
}

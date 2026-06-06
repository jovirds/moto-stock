import { Eye, EyeOff, LockKeyhole } from "lucide-react";
import { useState } from "react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";

type PasswordInputProps = {
  autoComplete: string;
  id: string;
  name: string;
  placeholder?: string;
  required?: boolean;
};

export function PasswordInput({ autoComplete, id, name, placeholder, required }: PasswordInputProps) {
  const [visible, setVisible] = useState(false);
  const Icon = visible ? EyeOff : Eye;

  return (
    <div className="relative">
      <LockKeyhole className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-muted-foreground" />
      <Input
        id={id}
        name={name}
        type={visible ? "text" : "password"}
        className="pl-9 pr-10"
        autoComplete={autoComplete}
        placeholder={placeholder}
        required={required}
      />
      <Button
        aria-label={visible ? "Ocultar senha" : "Mostrar senha"}
        className="absolute right-1 top-1 h-7 w-7 text-muted-foreground"
        onClick={() => setVisible((current) => !current)}
        size="icon"
        type="button"
        variant="ghost"
      >
        <Icon className="h-4 w-4" />
      </Button>
    </div>
  );
}

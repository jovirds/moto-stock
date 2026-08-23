import { useEffect, useRef, useState } from "react";
import { Search } from "lucide-react";
import { Input } from "@/components/ui/input";

export type AutocompleteOption = {
  value: string;
  label: string;
};

type AsyncAutocompleteProps = {
  value: string;
  placeholder: string;
  emptyMessage?: string;
  selectedLabel?: string;
  loadOptions: (search: string) => Promise<AutocompleteOption[]>;
  onChange: (value: string) => void;
};

export function AsyncAutocomplete({
  value,
  placeholder,
  emptyMessage = "Nenhum resultado encontrado",
  selectedLabel,
  loadOptions,
  onChange,
}: AsyncAutocompleteProps) {
  const [query, setQuery] = useState("");
  const [options, setOptions] = useState<AutocompleteOption[]>([]);
  const [open, setOpen] = useState(false);
  const [loading, setLoading] = useState(false);
  const loadOptionsRef = useRef(loadOptions);
  loadOptionsRef.current = loadOptions;

  useEffect(() => {
    if (!open) {
      return;
    }

    const timeout = window.setTimeout(async () => {
      try {
        setLoading(true);
        setOptions(await loadOptionsRef.current(query.trim()));
      } finally {
        setLoading(false);
      }
    }, 250);

    return () => window.clearTimeout(timeout);
  }, [open, query]);

  const selectedOption = options.find((option) => option.value === value);

  return (
    <div className="relative">
      <div className="relative">
        <Search className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-muted-foreground" />
        <Input
          value={selectedOption?.label ?? selectedLabel ?? (open ? query : "")}
          placeholder={placeholder}
          className="h-9 border-border pl-9"
          onFocus={() => {
            setOpen(true);
            setQuery("");
          }}
          onChange={(event) => {
            setOpen(true);
            setQuery(event.target.value);
            onChange("");
          }}
          onBlur={() => window.setTimeout(() => setOpen(false), 150)}
        />
      </div>

      {open && (
        <div className="absolute z-50 mt-1 max-h-56 w-full overflow-y-auto rounded-md border border-border bg-popover p-1 shadow-md">
          {loading ? (
            <p className="px-3 py-2 text-sm text-muted-foreground">Buscando...</p>
          ) : options.length === 0 ? (
            <p className="px-3 py-2 text-sm text-muted-foreground">{emptyMessage}</p>
          ) : (
            options.map((option) => (
              <button
                key={option.value}
                type="button"
                className="block w-full rounded-sm px-3 py-2 text-left text-sm hover:bg-accent"
                onMouseDown={(event) => event.preventDefault()}
                onClick={() => {
                  onChange(option.value);
                  setQuery("");
                  setOpen(false);
                }}
              >
                {option.label}
              </button>
            ))
          )}
        </div>
      )}
    </div>
  );
}
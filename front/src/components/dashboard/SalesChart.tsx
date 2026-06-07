import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from "recharts";

type SalesChartPoint = {
  name: string;
  vendas: number;
};

type SalesChartProps = {
  data: SalesChartPoint[];
  loading?: boolean;
};

export function SalesChart({ data, loading = false }: SalesChartProps) {
  return (
    <div className="w-full rounded-lg border border-border bg-card p-5 shadow-sm">
      <h3 className="text-sm font-medium text-muted-foreground mb-4">Vendas dos últimos 7 dias</h3>
      
      <div className="h-64">
        {loading ? (
          <div className="flex h-full items-center justify-center text-sm text-muted-foreground">
            Carregando gráfico...
          </div>
        ) : (
          <ResponsiveContainer width="100%" height="100%">
            <BarChart data={data}>
            
            <CartesianGrid strokeDasharray="3 3" stroke="hsl(220 12% 20%)" />
            
            <XAxis 
              dataKey="name" 
              stroke="hsl(220 10% 55%)" 
              fontSize={12} 
              tickLine={true} 
              axisLine={{ stroke: "hsl(220 12% 20%)" }} 
              dy={5} 
            />
            
            <YAxis 
              stroke="hsl(220 10% 55%)" 
              fontSize={12} 
              tickLine={true} 
              axisLine={{ stroke: "hsl(220 12% 20%)" }} // Linha vertical da esquerda de volta
              allowDecimals={false}
              dx={-5}
            />
            
            <Tooltip
              contentStyle={{
                backgroundColor: "hsl(220 15% 13%)",
                border: "1px solid hsl(220 12% 20%)",
                borderRadius: "6px",
                color: "hsl(220 10% 95%)",
              }}
              cursor={{ fill: "hsl(220 12% 20%)", opacity: 0.3 }}
            />
            
            <Bar dataKey="vendas" fill="hsl(20 90% 52%)" radius={[4, 4, 0, 0]} />
            
            </BarChart>
          </ResponsiveContainer>
        )}
      </div>
    </div>
  );
}

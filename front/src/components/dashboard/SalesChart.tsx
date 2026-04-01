import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from "recharts";

const recentSales = [
  { name: "qua.", vendas: 1 },
  { name: "qui.", vendas: 0 },
  { name: "sex.", vendas: 0 },
  { name: "sáb.", vendas: 2 },
  { name: "dom.", vendas: 3 },
  { name: "seg.", vendas: 0 },
  { name: "ter.", vendas: 1 },
];

export function SalesChart() {
  return (
    <div className="bg-card border border-border rounded-lg p-5 shadow-sm w-full">
      <h3 className="text-sm font-medium text-muted-foreground mb-4">Vendas dos últimos 7 dias</h3>
      
      <div className="h-64">
        <ResponsiveContainer width="100%" height="100%">
          <BarChart data={recentSales}>
            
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
              domain={[0, 4]} 
              ticks={[0, 1, 2, 3, 4]} 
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
      </div>
    </div>
  );
}
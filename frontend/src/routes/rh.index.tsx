import { createFileRoute } from "@tanstack/react-router";
import { useQuery } from "@tanstack/react-query";
import { CheckCircle2, FileSignature, FolderKanban, Users } from "lucide-react";
import { Bar, BarChart, CartesianGrid, Cell, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import { Skeleton } from "@/components/ui/skeleton";
import { ErrorState, PageHeader } from "@/components/app/common";
import { pageHead } from "@/components/app/head";
import { dashboardService, type DashboardRH } from "@/services/stagiaireService";

export const Route = createFileRoute("/rh/")({
  head: pageHead("Tableau de bord RH", "Vue d'ensemble des projets, candidatures et conventions de stage."),
  component: Dashboard,
});

function Dashboard() {
  // Une seule requête : GET /api/dashboard (statistiques calculées par le backend pour le rôle RH).
  const dash = useQuery({ queryKey: ["dashboard"], queryFn: () => dashboardService.get<DashboardRH>() });
  const loading = dash.isLoading;
  const d = dash.data;
  const stats = [
    { label: "Projets", value: d?.projets ?? 0, icon: FolderKanban },
    { label: "Candidatures", value: d?.candidatures ?? 0, icon: Users },
    { label: "Acceptées", value: d?.acceptees ?? 0, icon: CheckCircle2 },
    { label: "Conventions", value: d?.conventions ?? 0, icon: FileSignature },
  ];
  const parProjet = (d?.parProjet ?? []).map((p) => ({ name: p.titre.length > 22 ? p.titre.slice(0, 22) + "…" : p.titre, total: p.total }));
  const parStatut = [
    { name: "En attente", value: d?.parStatut.EN_ATTENTE ?? 0, color: "var(--warning)" },
    { name: "Acceptées", value: d?.parStatut.ACCEPTEE ?? 0, color: "var(--success)" },
    { name: "Refusées", value: d?.parStatut.REFUSEE ?? 0, color: "var(--destructive)" },
  ];
  if (dash.isError) return <div><PageHeader title="Tableau de bord" /><ErrorState error={dash.error} onRetry={() => void dash.refetch()} /></div>;
  return (
    <div>
      <PageHeader title="Tableau de bord" description="Suivi global de la campagne de stages." />
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        {stats.map((s) => (
          <div key={s.label} className="rounded-xl border bg-card p-5 shadow-card">
            <div className="flex items-center justify-between"><p className="text-sm text-muted-foreground">{s.label}</p><s.icon className="h-5 w-5 text-accent" /></div>
            {loading ? <Skeleton className="mt-3 h-8 w-16" /> : <p className="mt-2 font-display text-3xl font-semibold">{s.value}</p>}
          </div>
        ))}
      </div>
      <div className="mt-6 grid gap-4 lg:grid-cols-[2fr_1fr]">
        <div className="rounded-xl border bg-card p-5 shadow-card">
          <h2 className="mb-4 font-semibold">Candidatures par projet</h2>
          {loading ? <Skeleton className="h-64" /> : (
            <ResponsiveContainer width="100%" height={260}>
              <BarChart data={parProjet}><CartesianGrid strokeDasharray="3 3" stroke="var(--border)" /><XAxis dataKey="name" fontSize={11} /><YAxis allowDecimals={false} fontSize={12} /><Tooltip /><Bar dataKey="total" name="Candidatures" fill="var(--chart-1)" radius={[6, 6, 0, 0]} /></BarChart>
            </ResponsiveContainer>
          )}
        </div>
        <div className="rounded-xl border bg-card p-5 shadow-card">
          <h2 className="mb-4 font-semibold">Répartition des statuts</h2>
          {loading ? <Skeleton className="h-64" /> : (
            <>
              <ResponsiveContainer width="100%" height={200}>
                <PieChart><Pie data={parStatut} dataKey="value" innerRadius={50} outerRadius={80} paddingAngle={3}>{parStatut.map((s) => <Cell key={s.name} fill={s.color} />)}</Pie><Tooltip /></PieChart>
              </ResponsiveContainer>
              <ul className="space-y-1 text-sm">{parStatut.map((s) => <li key={s.name} className="flex items-center gap-2"><span className="h-2.5 w-2.5 rounded-full" style={{ background: s.color }} />{s.name}<span className="ml-auto font-medium">{s.value}</span></li>)}</ul>
            </>
          )}
        </div>
      </div>
    </div>
  );
}

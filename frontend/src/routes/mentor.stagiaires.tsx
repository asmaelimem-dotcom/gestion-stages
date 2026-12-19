import { createFileRoute } from "@tanstack/react-router";
import { useQuery } from "@tanstack/react-query";
import { Users } from "lucide-react";
import { Progress } from "@/components/ui/progress";
import { CardsSkeleton, EmptyState, ErrorState, PageHeader } from "@/components/app/common";
import { pageHead } from "@/components/app/head";
import { useAuth } from "@/context/AuthContext";
import { projetService } from "@/services/projetService";
import { candidatureService } from "@/services/candidatureService";
import { progressionTaches } from "@/lib/rules";
import { NIVEAU_LABELS } from "@/types";

export const Route = createFileRoute("/mentor/stagiaires")({
  head: pageHead("Mes stagiaires", "Suivi de l'avancement des stagiaires encadrés."),
  component: Stagiaires,
});

function Stagiaires() {
  const { session } = useAuth();
  const mentorId = session?.utilisateur.id ?? 0;
  const projets = useQuery({ queryKey: ["projets-mentor", mentorId], queryFn: () => projetService.getByMentor(mentorId) });
  const ids = (projets.data ?? []).map((p) => p.id);
  const cands = useQuery({ queryKey: ["candidatures-mentor", ids], queryFn: () => candidatureService.getByProjets(ids), enabled: projets.isSuccess });
  const stagiaires = (cands.data ?? []).filter((c) => c.statut === "ACCEPTEE");
  return (
    <div>
      <PageHeader title="Mes stagiaires" description="Progression calculée à partir des tâches terminées du projet." />
      {projets.isLoading || cands.isLoading ? <CardsSkeleton n={2} /> : projets.isError || cands.isError ? <ErrorState error={projets.error ?? cands.error} onRetry={() => { void projets.refetch(); void cands.refetch(); }} /> : stagiaires.length === 0 ? <EmptyState icon={Users} title="Aucun stagiaire" description="Vos stagiaires apparaîtront ici une fois leur candidature acceptée." /> : (
        <div className="grid gap-4 md:grid-cols-2">
          {stagiaires.map((s) => {
            const p = projets.data?.find((x) => x.id === s.projet.id);
            const pr = progressionTaches(p?.taches ?? []);
            return (
              <div key={s.id} className="rounded-xl border bg-card p-5 shadow-card">
                <div className="flex items-center gap-3">
                  <div className="flex h-10 w-10 items-center justify-center rounded-full bg-accent-soft font-semibold text-accent-foreground">{s.prenom[0]}{s.nomCandidate[0]}</div>
                  <div><p className="font-medium">{s.prenom} {s.nomCandidate}</p><p className="text-xs text-muted-foreground">{NIVEAU_LABELS[s.niveauEtudes.niveau]} · {s.email}</p></div>
                </div>
                <p className="mt-3 text-sm">{s.projet.titre}</p>
                <div className="mt-3"><div className="mb-1 flex justify-between text-xs text-muted-foreground"><span>{p?.taches.filter((t) => t.terminee).length ?? 0}/{p?.taches.length ?? 0} tâches</span><span>{pr} %</span></div><Progress value={pr} /></div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}

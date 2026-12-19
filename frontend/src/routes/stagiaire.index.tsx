import { createFileRoute, Link } from "@tanstack/react-router";
import { useQuery } from "@tanstack/react-query";
import { Briefcase, CalendarDays, CheckCircle2, Circle, FileSignature, UserRound } from "lucide-react";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Progress } from "@/components/ui/progress";
import { CardsSkeleton, EmptyState, ErrorState, formatDate, PageHeader } from "@/components/app/common";
import { pageHead } from "@/components/app/head";
import { stagiaireService } from "@/services/stagiaireService";
import { NIVEAU_LABELS } from "@/types";

export const Route = createFileRoute("/stagiaire/")({
  head: pageHead("Mon stage", "Votre stage DevTec : projet, mentor, tâches et convention."),
  component: MonStage,
});

/** Écran « Mon stage » (cas d'utilisation : le stagiaire consulte son stage, son projet, ses tâches). */
function MonStage() {
  const { data, isLoading, isError, error, refetch } = useQuery({ queryKey: ["mon-stage"], queryFn: stagiaireService.monStage });

  if (isLoading) return <CardsSkeleton n={3} />;
  if (isError) return <ErrorState error={error} onRetry={() => void refetch()} />;
  if (!data?.projet) {
    return (
      <div>
        <PageHeader title="Mon stage" />
        <EmptyState icon={Briefcase} title="Aucun stage pour l'instant" description="Votre stage apparaîtra ici dès que votre candidature aura été acceptée." />
      </div>
    );
  }
  const p = data.projet;
  const faites = p.taches.filter((t) => t.terminee).length;

  return (
    <div>
      <PageHeader title="Mon stage" description={`Bonjour ${data.stagiaire.prenom}, voici le suivi de votre stage.`} />
      <div className="grid gap-4 lg:grid-cols-3">
        <section className="rounded-xl border bg-card p-5 shadow-card lg:col-span-2">
          <div className="flex flex-wrap gap-1.5">{p.niveauxEtudes.map((n) => <Badge key={n.id} variant="secondary">{NIVEAU_LABELS[n.niveau]}</Badge>)}</div>
          <h2 className="mt-3 text-xl font-semibold">{p.titre}</h2>
          {p.description && <p className="mt-1 text-sm text-muted-foreground">{p.description}</p>}
          <p className="mt-3 flex items-center gap-2 text-sm text-muted-foreground"><CalendarDays className="h-4 w-4" /> Du {formatDate(p.dateDebut)} au {formatDate(p.dateFin)} · {p.duree} mois</p>
          <h3 className="mt-6 font-semibold">Objectifs</h3>
          <ul className="mt-2 space-y-1.5">{p.objectifs.map((o) => <li key={o} className="flex gap-2 text-sm"><CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0 text-accent" />{o}</li>)}</ul>
          <h3 className="mt-6 font-semibold">Compétences mobilisées</h3>
          <div className="mt-2 flex flex-wrap gap-1.5">{p.competencesRequises.map((c) => <Badge key={c.competence.id} variant="accent">{c.competence.libelle}</Badge>)}</div>
        </section>

        <div className="space-y-4">
          <section className="rounded-xl border bg-card p-5 shadow-card">
            <h3 className="flex items-center gap-2 font-semibold"><UserRound className="h-4 w-4 text-accent" /> Mon mentor</h3>
            {data.mentor ? (
              <div className="mt-2 text-sm">
                <p className="font-medium">{data.mentor.prenom} {data.mentor.nom}</p>
                <p className="text-muted-foreground">{data.mentor.specialite}</p>
                <p className="text-muted-foreground">{data.mentor.email}</p>
              </div>
            ) : <p className="mt-2 text-sm text-muted-foreground">Mentor à définir.</p>}
          </section>
          <section className="rounded-xl border bg-card p-5 shadow-card">
            <h3 className="flex items-center gap-2 font-semibold"><FileSignature className="h-4 w-4 text-accent" /> Ma convention</h3>
            {data.convention ? (
              <div className="mt-2 text-sm">
                <p>N° <span className="font-mono font-semibold">{data.convention.numero}</span></p>
                <p className="text-muted-foreground">Établie le {formatDate(data.convention.dateCreation)}</p>
                <Button asChild size="sm" variant="outline" className="mt-3"><Link to="/stagiaire/convention">Consulter</Link></Button>
              </div>
            ) : <p className="mt-2 text-sm text-muted-foreground">Le service RH n'a pas encore généré votre convention.</p>}
          </section>
        </div>
      </div>

      <section className="mt-4 rounded-xl border bg-card p-5 shadow-card">
        <div className="mb-2 flex justify-between text-sm"><span className="font-semibold">Avancement des tâches</span><span>{faites}/{p.taches.length} · <span className="font-semibold">{data.progression} %</span></span></div>
        <Progress value={data.progression} />
        {p.taches.length === 0 ? <p className="mt-4 text-sm text-muted-foreground">Votre mentor n'a pas encore défini de tâches.</p> : (
          <ul className="mt-4 divide-y">
            {p.taches.map((t) => (
              <li key={t.id} className="flex items-center gap-3 py-2 text-sm">
                {t.terminee ? <CheckCircle2 className="h-4 w-4 text-success" /> : <Circle className="h-4 w-4 text-muted-foreground" />}
                <span className={t.terminee ? "text-muted-foreground line-through" : ""}>{t.libelle}</span>
              </li>
            ))}
          </ul>
        )}
      </section>
    </div>
  );
}

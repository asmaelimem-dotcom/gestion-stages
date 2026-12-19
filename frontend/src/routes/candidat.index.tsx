import { useMemo, useState } from "react";
import { createFileRoute, Link } from "@tanstack/react-router";
import { useQuery } from "@tanstack/react-query";
import { CalendarClock, Clock, Search, UserRound } from "lucide-react";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { CardsSkeleton, EmptyState, ErrorState, formatDate, PageHeader, Pager, usePagination } from "@/components/app/common";
import { pageHead } from "@/components/app/head";
import { projetService } from "@/services/projetService";
import { competenceService } from "@/services/competenceService";
import { dateLimiteDepassee } from "@/lib/rules";
import { NIVEAU_LABELS, type Niveau } from "@/types";

export const Route = createFileRoute("/candidat/")({
  head: pageHead("Catalogue des stages", "Découvrez les projets de stage proposés par DevTec."),
  component: Catalogue,
});

function Catalogue() {
  const { data: projets, isLoading, isError, error, refetch } = useQuery({ queryKey: ["catalogue"], queryFn: projetService.getCatalogue });
  const { data: comps = [] } = useQuery({ queryKey: ["competences"], queryFn: competenceService.getAll });
  const [q, setQ] = useState("");
  const [niveau, setNiveau] = useState("all");
  const [comp, setComp] = useState("all");

  const filtered = useMemo(() => (projets ?? []).filter((p) =>
    (!q || p.titre.toLowerCase().includes(q.toLowerCase())) &&
    (niveau === "all" || p.niveauxEtudes.some((n) => n.niveau === niveau)) &&
    (comp === "all" || p.competencesRequises.some((c) => String(c.competence.id) === comp))), [projets, q, niveau, comp]);
  const pg = usePagination(filtered, 6);

  return (
    <div>
      <PageHeader title="Catalogue des stages" description="Trouvez le projet qui correspond à votre profil." />
      <div className="mb-6 grid gap-3 md:grid-cols-[1fr_200px_220px]">
        <div className="relative">
          <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <Input className="pl-9" placeholder="Rechercher un projet…" value={q} onChange={(e) => setQ(e.target.value)} />
        </div>
        <Select value={niveau} onValueChange={setNiveau}>
          <SelectTrigger><SelectValue placeholder="Niveau" /></SelectTrigger>
          <SelectContent>
            <SelectItem value="all">Tous les niveaux</SelectItem>
            {(Object.keys(NIVEAU_LABELS) as Niveau[]).map((n) => <SelectItem key={n} value={n}>{NIVEAU_LABELS[n]}</SelectItem>)}
          </SelectContent>
        </Select>
        <Select value={comp} onValueChange={setComp}>
          <SelectTrigger><SelectValue placeholder="Compétence" /></SelectTrigger>
          <SelectContent>
            <SelectItem value="all">Toutes les compétences</SelectItem>
            {comps.map((c) => <SelectItem key={c.id} value={String(c.id)}>{c.libelle}</SelectItem>)}
          </SelectContent>
        </Select>
      </div>
      {isLoading ? <CardsSkeleton /> : isError ? <ErrorState error={error} onRetry={() => void refetch()} /> : filtered.length === 0 ? (
        <EmptyState icon={Search} title="Aucun projet trouvé" description="Modifiez vos filtres ou votre recherche." />
      ) : (
        <>
          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
            {pg.slice.map((p) => {
              const ferme = dateLimiteDepassee(p);
              return (
                <article key={p.id} className="flex flex-col rounded-xl border bg-card p-5 shadow-card transition hover:-translate-y-0.5">
                  <div className="mb-3 flex flex-wrap gap-1.5">
                    {p.niveauxEtudes.map((n) => <Badge key={n.id} variant="secondary">{NIVEAU_LABELS[n.niveau]}</Badge>)}
                    {ferme && <Badge variant="danger">Clôturé</Badge>}
                  </div>
                  <h3 className="text-lg font-semibold leading-snug">{p.titre}</h3>
                  <div className="mt-3 space-y-1.5 text-sm text-muted-foreground">
                    <p className="flex items-center gap-2"><Clock className="h-4 w-4" /> {p.duree} mois · dès le {formatDate(p.dateDebut)}</p>
                    <p className="flex items-center gap-2"><UserRound className="h-4 w-4" /> {p.mentor ? `${p.mentor.prenom} ${p.mentor.nom}` : "Mentor à définir"}</p>
                    {p.dateLimite && <p className="flex items-center gap-2"><CalendarClock className="h-4 w-4" /> Candidatures jusqu'au {formatDate(p.dateLimite)}</p>}
                  </div>
                  <div className="mt-4 flex flex-wrap gap-1.5">
                    {p.competencesRequises.map((c) => <Badge key={c.competence.id} variant="accent">{c.competence.libelle}</Badge>)}
                  </div>
                  <Button asChild className="mt-5 self-start" variant="outline">
                    <Link to="/candidat/projets/$id" params={{ id: String(p.id) }}>Voir le détail</Link>
                  </Button>
                </article>
              );
            })}
          </div>
          <Pager {...pg} />
        </>
      )}
    </div>
  );
}

import { useMemo, useState } from "react";
import { createFileRoute } from "@tanstack/react-router";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { Check, Users, X } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { EmptyState, ErrorState, formatDate, PageHeader, Pager, ScoreBadge, StatutBadge, TableSkeleton, usePagination } from "@/components/app/common";
import { pageHead } from "@/components/app/head";
import { candidatureService } from "@/services/candidatureService";
import { projetService } from "@/services/projetService";
import { NIVEAU_LABELS, type Niveau, type StatutCandidature } from "@/types";

export const Route = createFileRoute("/rh/candidatures")({
  head: pageHead("Candidatures", "Classement des candidatures par score et décisions RH."),
  component: Candidatures,
});

function Candidatures() {
  const qc = useQueryClient();
  const { data = [], isLoading, isError, error, refetch } = useQuery({ queryKey: ["candidatures"], queryFn: candidatureService.getAll });
  const { data: projets = [] } = useQuery({ queryKey: ["projets"], queryFn: projetService.getAll });
  const [projet, setProjet] = useState("all");
  const [niveau, setNiveau] = useState("all");
  const filtered = useMemo(() => data
    // L'ordre (tri automatique) est calculé par le backend : on se contente de filtrer.
    .filter((c) => (projet === "all" || String(c.projet.id) === projet) && (niveau === "all" || c.niveauEtudes.niveau === niveau)), [data, projet, niveau]);
  const pg = usePagination(filtered);

  const mut = useMutation({
    mutationFn: (p: { id: number; statut: StatutCandidature }) => candidatureService.changerStatut(p.id, p.statut),
    onSuccess: (c) => {
      if (c.statut === "ACCEPTEE") toast.success("Candidature acceptée", { description: `Email de confirmation envoyé à ${c.email}.` });
      else toast("Candidature refusée", { description: `${c.prenom} ${c.nomCandidate} sera notifié(e).` });
      void qc.invalidateQueries({ queryKey: ["candidatures"] });
    },
    onError: (e: Error) => toast.error(e.message),
  });

  return (
    <div>
      <PageHeader title="Candidatures" description="Classées automatiquement : niveau d'études souhaité d'abord, puis score décroissant." />
      <div className="mb-4 flex flex-wrap gap-3">
        <Select value={projet} onValueChange={setProjet}>
          <SelectTrigger className="w-72"><SelectValue /></SelectTrigger>
          <SelectContent><SelectItem value="all">Tous les projets</SelectItem>{projets.map((p) => <SelectItem key={p.id} value={String(p.id)}>{p.titre}</SelectItem>)}</SelectContent>
        </Select>
        <Select value={niveau} onValueChange={setNiveau}>
          <SelectTrigger className="w-48"><SelectValue /></SelectTrigger>
          <SelectContent><SelectItem value="all">Tous les niveaux</SelectItem>{(Object.keys(NIVEAU_LABELS) as Niveau[]).map((n) => <SelectItem key={n} value={n}>{NIVEAU_LABELS[n]}</SelectItem>)}</SelectContent>
        </Select>
      </div>
      {isLoading ? <TableSkeleton /> : isError ? <ErrorState error={error} onRetry={() => void refetch()} /> : filtered.length === 0 ? <EmptyState icon={Users} title="Aucune candidature" description="Aucune candidature ne correspond à ces filtres." /> : (
        <div className="overflow-x-auto rounded-xl border bg-card shadow-card">
          <Table>
            <TableHeader><TableRow><TableHead>#</TableHead><TableHead>Candidat</TableHead><TableHead>Projet</TableHead><TableHead>Niveau</TableHead><TableHead>Date</TableHead><TableHead>Score</TableHead><TableHead>Statut</TableHead><TableHead className="text-right">Décision</TableHead></TableRow></TableHeader>
            <TableBody>
              {pg.slice.map((c, i) => (
                <TableRow key={c.id}>
                  <TableCell className="text-muted-foreground tabular-nums">{(pg.page - 1) * 8 + i + 1}</TableCell>
                  <TableCell><p className="font-medium">{c.prenom} {c.nomCandidate}</p><p className="text-xs text-muted-foreground">{c.email}</p></TableCell>
                  <TableCell className="max-w-56 text-sm">{c.projet.titre}</TableCell>
                  <TableCell>{NIVEAU_LABELS[c.niveauEtudes.niveau]}</TableCell>
                  <TableCell className="whitespace-nowrap">{formatDate(c.dateCandidature)}</TableCell>
                  <TableCell><ScoreBadge score={c.score} /></TableCell>
                  <TableCell><StatutBadge statut={c.statut} /></TableCell>
                  <TableCell className="text-right">
                    {c.statut === "EN_ATTENTE" ? (
                      <div className="flex justify-end gap-2">
                        <Button size="sm" variant="success" disabled={mut.isPending} onClick={() => mut.mutate({ id: c.id, statut: "ACCEPTEE" })}><Check className="h-4 w-4" /> Accepter</Button>
                        <Button size="sm" variant="outline" disabled={mut.isPending} onClick={() => mut.mutate({ id: c.id, statut: "REFUSEE" })}><X className="h-4 w-4" /> Refuser</Button>
                      </div>
                    ) : <span className="text-xs text-muted-foreground">Traitée</span>}
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
          <div className="px-4 pb-3"><Pager {...pg} /></div>
        </div>
      )}
    </div>
  );
}

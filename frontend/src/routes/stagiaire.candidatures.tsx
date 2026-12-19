import { createFileRoute, Link } from "@tanstack/react-router";
import { useQuery } from "@tanstack/react-query";
import { FileText } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { EmptyState, ErrorState, formatDate, PageHeader, Pager, StatutBadge, TableSkeleton, usePagination } from "@/components/app/common";
import { pageHead } from "@/components/app/head";
import { candidatureService } from "@/services/candidatureService";

export const Route = createFileRoute("/stagiaire/candidatures")({
  head: pageHead("Mes candidatures", "Suivez le statut de vos candidatures aux stages DevTec."),
  component: Mes,
});

/** Ancien écran « candidat / Mes candidatures », déplacé dans l'espace stagiaire (il nécessite un compte). */
function Mes() {
  const { data = [], isLoading, isError, error, refetch } = useQuery({ queryKey: ["mes-candidatures"], queryFn: () => candidatureService.getMesCandidatures() });
  const pg = usePagination(data);
  return (
    <div>
      <PageHeader title="Mes candidatures" description="Retrouvez l'état de chacune de vos candidatures." />
      {isLoading ? <TableSkeleton /> : isError ? <ErrorState error={error} onRetry={() => void refetch()} /> : data.length === 0 ? (
        <EmptyState icon={FileText} title="Aucune candidature pour l'instant" description="Parcourez le catalogue et postulez au projet qui vous intéresse." action={<Button asChild><Link to="/candidat">Voir le catalogue</Link></Button>} />
      ) : (
        <div className="rounded-xl border bg-card shadow-card">
          <Table>
            <TableHeader><TableRow><TableHead>Projet</TableHead><TableHead>Date</TableHead><TableHead>CV</TableHead><TableHead>Statut</TableHead></TableRow></TableHeader>
            <TableBody>
              {pg.slice.map((c) => (
                <TableRow key={c.id}>
                  <TableCell className="font-medium">{c.projet.titre}</TableCell>
                  <TableCell>{formatDate(c.dateCandidature)}</TableCell>
                  <TableCell className="text-muted-foreground">{c.cvNom}</TableCell>
                  <TableCell><StatutBadge statut={c.statut} /></TableCell>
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

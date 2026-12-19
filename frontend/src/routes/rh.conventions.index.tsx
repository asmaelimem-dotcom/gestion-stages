import { createFileRoute, Link } from "@tanstack/react-router";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { FilePlus2, FileSignature } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { EmptyState, ErrorState, formatDate, PageHeader, Pager, TableSkeleton, usePagination } from "@/components/app/common";
import { pageHead } from "@/components/app/head";
import { candidatureService } from "@/services/candidatureService";
import { conventionService } from "@/services/conventionService";

export const Route = createFileRoute("/rh/conventions/")({
  head: pageHead("Conventions de stage", "Génération et consultation des conventions de stage."),
  component: Conventions,
});

function Conventions() {
  const qc = useQueryClient();
  const convs = useQuery({ queryKey: ["conventions"], queryFn: conventionService.getAll });
  const cands = useQuery({ queryKey: ["candidatures"], queryFn: candidatureService.getAll });
  const deja = new Set((convs.data ?? []).map((c) => c.candidature.id));
  const aGenerer = (cands.data ?? []).filter((c) => c.statut === "ACCEPTEE" && !deja.has(c.id));
  const pg = usePagination(convs.data ?? []);
  const gen = useMutation({
    mutationFn: conventionService.generer,
    onSuccess: (c) => { toast.success(`Convention n° ${c.numero} générée`); void qc.invalidateQueries({ queryKey: ["conventions"] }); void qc.invalidateQueries({ queryKey: ["candidatures"] }); },
    onError: (e: Error) => toast.error(e.message),
  });

  return (
    <div className="space-y-8">
      <PageHeader title="Conventions de stage" description="Générez une convention pour chaque candidat accepté." />
      <section>
        <h2 className="mb-3 font-semibold">Candidats acceptés sans convention</h2>
        {cands.isLoading ? <TableSkeleton rows={2} /> : aGenerer.length === 0 ? (
          <p className="rounded-lg border border-dashed bg-card p-4 text-sm text-muted-foreground">Tous les candidats acceptés ont déjà une convention.</p>
        ) : (
          <div className="grid gap-3 md:grid-cols-2">
            {aGenerer.map((c) => (
              <div key={c.id} className="flex items-center justify-between gap-3 rounded-xl border bg-card p-4 shadow-card">
                <div><p className="font-medium">{c.prenom} {c.nomCandidate}</p><p className="text-sm text-muted-foreground">{c.projet.titre}</p></div>
                <Button variant="accent" size="sm" disabled={gen.isPending} onClick={() => gen.mutate(c.id)}><FilePlus2 className="h-4 w-4" /> Générer</Button>
              </div>
            ))}
          </div>
        )}
      </section>
      <section>
        <h2 className="mb-3 font-semibold">Conventions émises</h2>
        {convs.isLoading ? <TableSkeleton /> : convs.isError ? <ErrorState error={convs.error} onRetry={() => void convs.refetch()} /> : (convs.data ?? []).length === 0 ? <EmptyState icon={FileSignature} title="Aucune convention" /> : (
          <div className="overflow-x-auto rounded-xl border bg-card shadow-card">
            <Table>
              <TableHeader><TableRow><TableHead>N°</TableHead><TableHead>Stagiaire</TableHead><TableHead>Projet</TableHead><TableHead>Mentor</TableHead><TableHead>Créée le</TableHead><TableHead /></TableRow></TableHeader>
              <TableBody>
                {pg.slice.map((c) => (
                  <TableRow key={c.numero}>
                    <TableCell className="font-mono font-medium">{c.numero}</TableCell>
                    <TableCell>{c.candidature.prenom} {c.candidature.nomCandidate}</TableCell>
                    <TableCell className="max-w-56 text-sm">{c.projet.titre}</TableCell>
                    <TableCell>{c.mentor ? `${c.mentor.prenom} ${c.mentor.nom}` : "—"}</TableCell>
                    <TableCell>{formatDate(c.dateCreation)}</TableCell>
                    <TableCell className="text-right"><Button asChild size="sm" variant="outline"><Link to="/rh/conventions/$numero" params={{ numero: c.numero }}>Aperçu</Link></Button></TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
            <div className="px-4 pb-3"><Pager {...pg} /></div>
          </div>
        )}
      </section>
    </div>
  );
}

import { useState } from "react";
import { createFileRoute } from "@tanstack/react-router";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { Pencil, Plus, Tags, Trash2 } from "lucide-react";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { EmptyState, ErrorState, PageHeader, Pager, TableSkeleton, usePagination } from "@/components/app/common";
import { pageHead } from "@/components/app/head";
import { competenceService } from "@/services/competenceService";
import { NIVEAU_LABELS } from "@/types";

export const Route = createFileRoute("/rh/competences")({
  head: pageHead("Compétences et niveaux", "Référentiel des compétences et des niveaux d'études."),
  component: Competences,
});

/** Écran ajouté (cas d'utilisation « gérer les compétences » du RH, absent du front d'origine). */
function Competences() {
  const qc = useQueryClient();
  const { data = [], isLoading, isError, error, refetch } = useQuery({ queryKey: ["competences"], queryFn: competenceService.getAll });
  const { data: niveaux = [] } = useQuery({ queryKey: ["niveaux"], queryFn: competenceService.getNiveaux });
  const [edit, setEdit] = useState<{ id?: number; libelle: string } | null>(null);
  const pg = usePagination(data, 10);
  const refresh = () => void qc.invalidateQueries({ queryKey: ["competences"] });
  const onErr = (e: Error) => toast.error(e.message);

  const save = useMutation({
    mutationFn: (x: { id?: number | undefined; libelle: string }) => (x.id ? competenceService.update(x.id, x.libelle) : competenceService.create(x.libelle)),
    onSuccess: () => { toast.success("Compétence enregistrée"); setEdit(null); refresh(); },
    onError: onErr,
  });
  const del = useMutation({ mutationFn: competenceService.remove, onSuccess: () => { toast.success("Compétence supprimée"); refresh(); }, onError: onErr });

  function submit() {
    if (!edit) return;
    if (edit.libelle.trim().length < 2) { toast.error("Le libellé doit contenir au moins 2 caractères."); return; }
    save.mutate({ id: edit.id, libelle: edit.libelle.trim() });
  }

  return (
    <div>
      <PageHeader title="Compétences" description="Compétences proposées dans les projets et les candidatures." actions={<Button onClick={() => setEdit({ libelle: "" })}><Plus className="h-4 w-4" /> Nouvelle compétence</Button>} />
      <div className="mb-6 flex flex-wrap items-center gap-2 text-sm text-muted-foreground">
        Niveaux d'études : {niveaux.map((n) => <Badge key={n.id} variant="secondary">{NIVEAU_LABELS[n.niveau]}</Badge>)}
      </div>
      {isLoading ? <TableSkeleton /> : isError ? <ErrorState error={error} onRetry={() => void refetch()} /> : data.length === 0 ? <EmptyState icon={Tags} title="Aucune compétence" /> : (
        <div className="overflow-x-auto rounded-xl border bg-card shadow-card">
          <Table>
            <TableHeader><TableRow><TableHead>Libellé</TableHead><TableHead className="text-right">Actions</TableHead></TableRow></TableHeader>
            <TableBody>
              {pg.slice.map((c) => (
                <TableRow key={c.id}>
                  <TableCell className="font-medium">{c.libelle}</TableCell>
                  <TableCell className="text-right">
                    <Button size="icon" variant="ghost" aria-label="Modifier" onClick={() => setEdit({ id: c.id, libelle: c.libelle })}><Pencil className="h-4 w-4" /></Button>
                    <Button size="icon" variant="ghost" aria-label="Supprimer" onClick={() => { if (confirm(`Supprimer la compétence « ${c.libelle} » ?`)) del.mutate(c.id); }}><Trash2 className="h-4 w-4 text-destructive" /></Button>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
          <div className="px-4 pb-3"><Pager {...pg} /></div>
        </div>
      )}
      <Dialog open={!!edit} onOpenChange={(o) => !o && setEdit(null)}>
        <DialogContent>
          <DialogHeader><DialogTitle>{edit?.id ? "Modifier la compétence" : "Nouvelle compétence"}</DialogTitle></DialogHeader>
          {edit && <div><Label htmlFor="libelle">Libellé</Label><Input id="libelle" className="mt-1.5" value={edit.libelle} onChange={(e) => setEdit({ ...edit, libelle: e.target.value })} /></div>}
          <DialogFooter><Button variant="outline" onClick={() => setEdit(null)}>Annuler</Button><Button onClick={submit} disabled={save.isPending}>Enregistrer</Button></DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}

import { useState, type FormEvent } from "react";
import { createFileRoute, Link } from "@tanstack/react-router";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { ArrowLeft, Check, ListTodo, Pencil, Plus, Trash2, X } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Checkbox } from "@/components/ui/checkbox";
import { Input } from "@/components/ui/input";
import { Progress } from "@/components/ui/progress";
import { Skeleton } from "@/components/ui/skeleton";
import { EmptyState, ErrorState, PageHeader } from "@/components/app/common";
import { pageHead } from "@/components/app/head";
import { projetService } from "@/services/projetService";
import { progressionTaches } from "@/lib/rules";

export const Route = createFileRoute("/mentor/projets/$id")({
  head: pageHead("Tâches du projet", "Gestion des tâches d'un projet de stage."),
  component: Taches,
});

function Taches() {
  const { id } = Route.useParams();
  const pid = Number(id);
  const qc = useQueryClient();
  const { data: p, isLoading, isError, error, refetch } = useQuery({ queryKey: ["projet", id], queryFn: () => projetService.getById(pid) });
  const [lib, setLib] = useState("");
  const [edit, setEdit] = useState<{ id: number; libelle: string } | null>(null);
  const refresh = () => { void qc.invalidateQueries({ queryKey: ["projet", id] }); void qc.invalidateQueries({ queryKey: ["projets-mentor"] }); };
  const onErr = (e: Error) => toast.error(e.message);
  const add = useMutation({ mutationFn: (l: string) => projetService.addTache(pid, l), onSuccess: () => { setLib(""); toast.success("Tâche ajoutée"); refresh(); }, onError: onErr });
  const upd = useMutation({ mutationFn: (x: { id: number; patch: { libelle?: string; terminee?: boolean } }) => projetService.updateTache(pid, x.id, x.patch), onSuccess: () => { setEdit(null); refresh(); }, onError: onErr });
  const del = useMutation({ mutationFn: (tid: number) => projetService.removeTache(pid, tid), onSuccess: () => { toast.success("Tâche supprimée"); refresh(); }, onError: onErr });

  if (isError) return <ErrorState error={error} onRetry={() => void refetch()} />;
  if (isLoading || !p) return <Skeleton className="h-96" />;
  const pr = progressionTaches(p.taches);
  function submit(e: FormEvent) { e.preventDefault(); if (lib.trim().length < 3) { toast.error("Le libellé doit contenir au moins 3 caractères."); return; } add.mutate(lib.trim()); }

  return (
    <div className="max-w-3xl">
      <Link to="/mentor" className="mb-4 inline-flex items-center gap-1 text-sm text-muted-foreground hover:text-foreground"><ArrowLeft className="h-4 w-4" /> Mes projets</Link>
      <PageHeader title={p.titre} description="Ajoutez les tâches et marquez-les comme terminées." />
      <div className="mb-6 rounded-xl border bg-card p-5 shadow-card">
        <div className="mb-2 flex justify-between text-sm"><span>Avancement</span><span className="font-semibold">{pr} %</span></div>
        <Progress value={pr} />
      </div>
      <form onSubmit={submit} className="mb-4 flex gap-2"><Input placeholder="Nouvelle tâche…" value={lib} onChange={(e) => setLib(e.target.value)} /><Button type="submit" disabled={add.isPending}><Plus className="h-4 w-4" /> Ajouter</Button></form>
      {p.taches.length === 0 ? <EmptyState icon={ListTodo} title="Aucune tâche" description="Découpez le projet en tâches pour suivre la progression." /> : (
        <ul className="divide-y rounded-xl border bg-card shadow-card">
          {p.taches.map((t) => (
            <li key={t.id} className="flex items-center gap-3 p-3">
              <Checkbox checked={t.terminee} onCheckedChange={(v) => upd.mutate({ id: t.id, patch: { terminee: !!v } })} aria-label="Terminée" />
              {edit?.id === t.id ? (
                <>
                  <Input className="h-8" value={edit.libelle} onChange={(e) => setEdit({ ...edit, libelle: e.target.value })} />
                  <Button size="icon" variant="ghost" aria-label="Valider" onClick={() => edit.libelle.trim() && upd.mutate({ id: t.id, patch: { libelle: edit.libelle.trim() } })}><Check className="h-4 w-4" /></Button>
                  <Button size="icon" variant="ghost" aria-label="Annuler" onClick={() => setEdit(null)}><X className="h-4 w-4" /></Button>
                </>
              ) : (
                <>
                  <span className={`flex-1 text-sm ${t.terminee ? "text-muted-foreground line-through" : ""}`}>{t.libelle}</span>
                  <Button size="icon" variant="ghost" aria-label="Modifier" onClick={() => setEdit({ id: t.id, libelle: t.libelle })}><Pencil className="h-4 w-4" /></Button>
                  <Button size="icon" variant="ghost" aria-label="Supprimer" onClick={() => del.mutate(t.id)}><Trash2 className="h-4 w-4 text-destructive" /></Button>
                </>
              )}
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}

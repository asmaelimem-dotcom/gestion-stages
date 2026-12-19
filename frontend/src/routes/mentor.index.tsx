import { useState } from "react";
import { createFileRoute, Link } from "@tanstack/react-router";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { FolderKanban, Pencil, Plus, Trash2 } from "lucide-react";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Checkbox } from "@/components/ui/checkbox";
import { Dialog, DialogContent, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Progress } from "@/components/ui/progress";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Textarea } from "@/components/ui/textarea";
import { CardsSkeleton, EmptyState, ErrorState, formatDate, PageHeader } from "@/components/app/common";
import { pageHead } from "@/components/app/head";
import { useAuth } from "@/context/AuthContext";
import { projetService } from "@/services/projetService";
import { competenceService } from "@/services/competenceService";
import { progressionTaches } from "@/lib/rules";
import { NIVEAU_LABELS, type Niveau, type ProjetInput, type ProjetStage } from "@/types";

export const Route = createFileRoute("/mentor/")({
  head: pageHead("Mes projets", "Créez et gérez vos projets de stage."),
  component: MesProjets,
});

type Form = { id?: number; titre: string; description: string; dateDebut: string; dateFin: string; duree: string; objectifs: string; niveaux: Niveau[]; comps: { competenceId: number; poids: number }[] };
const vide: Form = { titre: "", description: "", dateDebut: "", dateFin: "", duree: "", objectifs: "", niveaux: [], comps: [] };
const toForm = (p: ProjetStage): Form => ({ id: p.id, titre: p.titre, description: p.description ?? "", dateDebut: p.dateDebut, dateFin: p.dateFin, duree: String(p.duree), objectifs: p.objectifs.join("\n"), niveaux: p.niveauxEtudes.map((n) => n.niveau), comps: p.competencesRequises.map((c) => ({ competenceId: c.competence.id, poids: c.poids })) });

function MesProjets() {
  const { session } = useAuth();
  const mentorId = session?.utilisateur.id ?? 0;
  const qc = useQueryClient();
  const { data = [], isLoading, isError, error, refetch } = useQuery({ queryKey: ["projets-mentor", mentorId], queryFn: () => projetService.getByMentor(mentorId) });
  const { data: comps = [] } = useQuery({ queryKey: ["competences"], queryFn: competenceService.getAll });
  const [f, setF] = useState<Form | null>(null);
  const [err, setErr] = useState<string | null>(null);
  const refresh = () => { void qc.invalidateQueries({ queryKey: ["projets-mentor"] }); void qc.invalidateQueries({ queryKey: ["projets"] }); };

  const save = useMutation({
    mutationFn: (p: { id?: number | undefined; input: ProjetInput }) => (p.id ? projetService.update(p.id, p.input) : projetService.create(p.input)),
    onSuccess: () => { toast.success("Projet enregistré"); setF(null); refresh(); },
    onError: (e: Error) => setErr(e.message),
  });
  const del = useMutation({ mutationFn: projetService.remove, onSuccess: () => { toast.success("Projet supprimé"); refresh(); }, onError: (e: Error) => toast.error(e.message) });

  function submit() {
    if (!f) return;
    if (f.titre.trim().length < 5) return setErr("Le titre doit contenir au moins 5 caractères.");
    if (!f.dateDebut || !f.dateFin) return setErr("Les dates de début et de fin sont obligatoires.");
    if (f.dateFin <= f.dateDebut) return setErr("La date de fin doit être après la date de début.");
    const duree = Number(f.duree);
    if (!duree || duree < 1 || duree > 12) return setErr("La durée doit être comprise entre 1 et 12 mois.");
    if (f.niveaux.length === 0) return setErr("Choisissez au moins un niveau d'études.");
    if (f.comps.length === 0) return setErr("Ajoutez au moins une compétence requise.");
    setErr(null);
    return save.mutate({ id: f.id, input: { titre: f.titre.trim(), description: f.description.trim(), dateDebut: f.dateDebut, dateFin: f.dateFin, duree, objectifs: f.objectifs.split("\n").map((s) => s.trim()).filter(Boolean), niveaux: f.niveaux, competencesRequises: f.comps, ...(f.id ? {} : { mentorId }) } });
  }

  const libres = comps.filter((c) => !f?.comps.some((x) => x.competenceId === c.id));

  return (
    <div>
      <PageHeader title="Mes projets" description="Créez vos projets, définissez les compétences et suivez l'avancement." actions={<Button onClick={() => { setErr(null); setF(vide); }}><Plus className="h-4 w-4" /> Nouveau projet</Button>} />
      {isLoading ? <CardsSkeleton n={3} /> : isError ? <ErrorState error={error} onRetry={() => void refetch()} /> : data.length === 0 ? <EmptyState icon={FolderKanban} title="Aucun projet" description="Créez votre premier projet de stage." /> : (
        <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
          {data.map((p) => {
            const pr = progressionTaches(p.taches);
            return (
              <article key={p.id} className="flex flex-col rounded-xl border bg-card p-5 shadow-card">
                <div className="flex items-start justify-between gap-2">
                  <h3 className="font-semibold leading-snug">{p.titre}</h3>
                  {p.publie ? <Badge variant="success">Publié</Badge> : <Badge variant="secondary">Brouillon</Badge>}
                </div>
                <p className="mt-1 text-sm text-muted-foreground">{formatDate(p.dateDebut)} → {formatDate(p.dateFin)} · {p.duree} mois</p>
                <div className="mt-3 flex flex-wrap gap-1.5">{p.competencesRequises.map((c) => <Badge key={c.competence.id} variant="accent">{c.competence.libelle} · {c.poids}</Badge>)}</div>
                <div className="mt-4"><div className="mb-1 flex justify-between text-xs text-muted-foreground"><span>{p.taches.length} tâche(s)</span><span>{pr} %</span></div><Progress value={pr} /></div>
                <div className="mt-5 flex gap-2">
                  <Button asChild size="sm" className="flex-1"><Link to="/mentor/projets/$id" params={{ id: String(p.id) }}>Tâches</Link></Button>
                  <Button size="icon" variant="outline" aria-label="Modifier" onClick={() => { setErr(null); setF(toForm(p)); }}><Pencil className="h-4 w-4" /></Button>
                  <Button size="icon" variant="outline" aria-label="Supprimer" onClick={() => { if (confirm("Supprimer ce projet ?")) del.mutate(p.id); }}><Trash2 className="h-4 w-4 text-destructive" /></Button>
                </div>
              </article>
            );
          })}
        </div>
      )}
      <Dialog open={!!f} onOpenChange={(o) => !o && setF(null)}>
        <DialogContent className="max-h-[90vh] max-w-2xl overflow-y-auto">
          <DialogHeader><DialogTitle>{f?.id ? "Modifier le projet" : "Nouveau projet"}</DialogTitle></DialogHeader>
          {f && (
            <div className="space-y-4">
              <div><Label htmlFor="titre">Titre</Label><Input id="titre" className="mt-1.5" value={f.titre} onChange={(e) => setF({ ...f, titre: e.target.value })} /></div>
              <div><Label htmlFor="desc">Description</Label><Textarea id="desc" className="mt-1.5" rows={2} value={f.description} onChange={(e) => setF({ ...f, description: e.target.value })} /></div>
              <div className="grid grid-cols-3 gap-3">
                <div><Label htmlFor="dd">Début</Label><Input id="dd" type="date" className="mt-1.5" value={f.dateDebut} onChange={(e) => setF({ ...f, dateDebut: e.target.value })} /></div>
                <div><Label htmlFor="df">Fin</Label><Input id="df" type="date" className="mt-1.5" value={f.dateFin} onChange={(e) => setF({ ...f, dateFin: e.target.value })} /></div>
                <div><Label htmlFor="du">Durée (mois)</Label><Input id="du" type="number" min={1} max={12} className="mt-1.5" value={f.duree} onChange={(e) => setF({ ...f, duree: e.target.value })} /></div>
              </div>
              <div>
                <Label>Niveaux souhaités</Label>
                <div className="mt-2 flex gap-4">{(Object.keys(NIVEAU_LABELS) as Niveau[]).map((n) => (
                  <label key={n} className="flex items-center gap-2 text-sm"><Checkbox checked={f.niveaux.includes(n)} onCheckedChange={(v) => setF({ ...f, niveaux: v ? [...f.niveaux, n] : f.niveaux.filter((x) => x !== n) })} />{NIVEAU_LABELS[n]}</label>
                ))}</div>
              </div>
              <div>
                <Label>Compétences requises (poids 1 à 5)</Label>
                <div className="mt-2 space-y-2">
                  {f.comps.map((c, i) => (
                    <div key={c.competenceId} className="flex items-center gap-2">
                      <span className="flex-1 text-sm">{comps.find((x) => x.id === c.competenceId)?.libelle}</span>
                      <Select value={String(c.poids)} onValueChange={(v) => setF({ ...f, comps: f.comps.map((x, j) => (j === i ? { ...x, poids: Number(v) } : x)) })}>
                        <SelectTrigger className="h-8 w-20"><SelectValue /></SelectTrigger>
                        <SelectContent>{[1, 2, 3, 4, 5].map((n) => <SelectItem key={n} value={String(n)}>{n}</SelectItem>)}</SelectContent>
                      </Select>
                      <Button size="icon" variant="ghost" aria-label="Retirer" onClick={() => setF({ ...f, comps: f.comps.filter((_, j) => j !== i) })}><Trash2 className="h-4 w-4" /></Button>
                    </div>
                  ))}
                  {libres.length > 0 && (
                    <Select value="" onValueChange={(v) => setF({ ...f, comps: [...f.comps, { competenceId: Number(v), poids: 3 }] })}>
                      <SelectTrigger className="h-9"><SelectValue placeholder="+ Ajouter une compétence" /></SelectTrigger>
                      <SelectContent>{libres.map((c) => <SelectItem key={c.id} value={String(c.id)}>{c.libelle}</SelectItem>)}</SelectContent>
                    </Select>
                  )}
                </div>
              </div>
              <div><Label htmlFor="obj">Objectifs (un par ligne)</Label><Textarea id="obj" className="mt-1.5" rows={3} value={f.objectifs} onChange={(e) => setF({ ...f, objectifs: e.target.value })} /></div>
              {err && <p role="alert" className="rounded-md bg-destructive-soft px-3 py-2 text-sm text-destructive">{err}</p>}
            </div>
          )}
          <DialogFooter><Button variant="outline" onClick={() => setF(null)}>Annuler</Button><Button onClick={submit} disabled={save.isPending}>Enregistrer</Button></DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}

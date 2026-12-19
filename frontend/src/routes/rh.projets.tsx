import { useMemo, useState } from "react";
import { createFileRoute } from "@tanstack/react-router";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { FolderKanban, Search, Trash2 } from "lucide-react";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Switch } from "@/components/ui/switch";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { EmptyState, ErrorState, formatDate, PageHeader, Pager, TableSkeleton, usePagination } from "@/components/app/common";
import { pageHead } from "@/components/app/head";
import { projetService } from "@/services/projetService";
import { compteService } from "@/services/compteService";
import type { ProjetStage } from "@/types";

export const Route = createFileRoute("/rh/projets")({
  head: pageHead("Gestion des projets", "Publiez les projets de stage et fixez les dates limites de candidature."),
  component: Projets,
});

function Projets() {
  const qc = useQueryClient();
  const { data = [], isLoading, isError, error, refetch } = useQuery({ queryKey: ["projets"], queryFn: projetService.getAll });
  const { data: mentors = [] } = useQuery({ queryKey: ["mentors"], queryFn: compteService.getMentors });
  const [q, setQ] = useState("");
  const [edit, setEdit] = useState<ProjetStage | null>(null);
  const [form, setForm] = useState({ publie: false, dateLimite: "" });
  const filtered = useMemo(() => data.filter((p) => p.titre.toLowerCase().includes(q.toLowerCase())), [data, q]);
  const pg = usePagination(filtered);
  const refresh = () => { void qc.invalidateQueries({ queryKey: ["projets"] }); void qc.invalidateQueries({ queryKey: ["catalogue"] }); };

  const pub = useMutation({
    mutationFn: (p: { id: number; publie: boolean; dateLimite: string | null }) => projetService.publier(p.id, p.publie, p.dateLimite),
    onSuccess: (p) => { toast.success(p.publie ? "Projet publié au catalogue" : "Projet retiré du catalogue"); refresh(); setEdit(null); },
    onError: (e: Error) => toast.error(e.message),
  });
  const aff = useMutation({
    mutationFn: (p: { id: number; mentorId: number | null }) => projetService.affecterMentor(p.id, p.mentorId),
    onSuccess: () => { toast.success("Mentor affecté"); refresh(); },
    onError: (e: Error) => toast.error(e.message),
  });
  const del = useMutation({
    mutationFn: projetService.remove,
    onSuccess: () => { toast.success("Projet supprimé (avec ses tâches)"); refresh(); },
    onError: (e: Error) => toast.error(e.message),
  });

  return (
    <div>
      <PageHeader title="Projets de stage" description="Publiez les projets et gérez leur période de candidature." />
      <div className="relative mb-4 max-w-sm">
        <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
        <Input className="pl-9" placeholder="Rechercher…" value={q} onChange={(e) => setQ(e.target.value)} />
      </div>
      {isLoading ? <TableSkeleton /> : isError ? <ErrorState error={error} onRetry={() => void refetch()} /> : filtered.length === 0 ? <EmptyState icon={FolderKanban} title="Aucun projet" description="Les mentors créent les projets depuis leur espace." /> : (
        <div className="overflow-x-auto rounded-xl border bg-card shadow-card">
          <Table>
            <TableHeader><TableRow><TableHead>Titre</TableHead><TableHead>Période</TableHead><TableHead>Mentor</TableHead><TableHead>Date limite</TableHead><TableHead>Statut</TableHead><TableHead className="text-right">Actions</TableHead></TableRow></TableHeader>
            <TableBody>
              {pg.slice.map((p) => (
                <TableRow key={p.id}>
                  <TableCell className="max-w-64 font-medium">{p.titre}</TableCell>
                  <TableCell className="whitespace-nowrap text-sm">{formatDate(p.dateDebut)} · {p.duree} mois</TableCell>
                  <TableCell>
                    <Select value={p.mentor ? String(p.mentor.id) : "none"} onValueChange={(v) => aff.mutate({ id: p.id, mentorId: v === "none" ? null : Number(v) })}>
                      <SelectTrigger className="h-8 w-44"><SelectValue /></SelectTrigger>
                      <SelectContent><SelectItem value="none">Non affecté</SelectItem>{mentors.map((m) => <SelectItem key={m.id} value={String(m.id)}>{m.prenom} {m.nom}</SelectItem>)}</SelectContent>
                    </Select>
                  </TableCell>
                  <TableCell>{formatDate(p.dateLimite)}</TableCell>
                  <TableCell>{p.publie ? <Badge variant="success">Publié</Badge> : <Badge variant="secondary">Brouillon</Badge>}</TableCell>
                  <TableCell className="whitespace-nowrap text-right">
                    <Button size="sm" variant="outline" onClick={() => { setEdit(p); setForm({ publie: p.publie, dateLimite: p.dateLimite ?? "" }); }}>Publication</Button>
                    <Button size="icon" variant="ghost" aria-label="Supprimer" onClick={() => { if (confirm(`Supprimer le projet « ${p.titre} » et ses tâches ?`)) del.mutate(p.id); }}><Trash2 className="h-4 w-4 text-destructive" /></Button>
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
          <DialogHeader><DialogTitle>Publication du projet</DialogTitle></DialogHeader>
          <p className="text-sm text-muted-foreground">{edit?.titre}</p>
          <div className="flex items-center justify-between rounded-md border p-3"><Label htmlFor="pub">Publier au catalogue</Label><Switch id="pub" checked={form.publie} onCheckedChange={(v) => setForm({ ...form, publie: v })} /></div>
          <div><Label htmlFor="dl">Date limite des candidatures</Label><Input id="dl" type="date" className="mt-1.5" value={form.dateLimite} onChange={(e) => setForm({ ...form, dateLimite: e.target.value })} /></div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setEdit(null)}>Annuler</Button>
            <Button disabled={pub.isPending} onClick={() => {
              if (form.publie && !form.dateLimite) { toast.error("Indiquez une date limite avant de publier."); return; }
              if (edit) pub.mutate({ id: edit.id, publie: form.publie, dateLimite: form.dateLimite || null });
            }}>Enregistrer</Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}

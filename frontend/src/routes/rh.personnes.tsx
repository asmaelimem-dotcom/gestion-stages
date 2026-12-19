import { useState } from "react";
import { createFileRoute } from "@tanstack/react-router";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { Pencil, Plus, Trash2 } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { EmptyState, ErrorState, PageHeader, Pager, TableSkeleton, usePagination } from "@/components/app/common";
import { pageHead } from "@/components/app/head";
import { compteService } from "@/services/compteService";

export const Route = createFileRoute("/rh/personnes")({
  head: pageHead("Stagiaires et mentors", "Gestion des stagiaires et des mentors DevTec."),
  component: Personnes,
});

type P = { id?: number; nom: string; prenom: string; email: string; telephone: string; adresse: string; specialite?: string | undefined };
const vide: P = { nom: "", prenom: "", email: "", telephone: "", adresse: "" };

function Personnes() {
  return (
    <div>
      <PageHeader title="Stagiaires et mentors" description="Ajoutez, modifiez ou supprimez les personnes (informations personnelles gérées par le RH)." />
      <Tabs defaultValue="stagiaires">
        <TabsList><TabsTrigger value="stagiaires">Stagiaires</TabsTrigger><TabsTrigger value="mentors">Mentors</TabsTrigger><TabsTrigger value="agents">Agents RH</TabsTrigger></TabsList>
        <TabsContent value="stagiaires"><Liste kind="stagiaires" /></TabsContent>
        <TabsContent value="mentors"><Liste kind="mentors" /></TabsContent>
        <TabsContent value="agents"><Liste kind="agents" /></TabsContent>
      </Tabs>
    </div>
  );
}

type Kind = "stagiaires" | "mentors" | "agents";
const API: Record<Kind, { lister: () => Promise<P[]>; enregistrer: (p: P) => Promise<unknown>; supprimer: (id: number) => Promise<void>; libelle: string }> = {
  stagiaires: { lister: compteService.getStagiaires, enregistrer: (p) => compteService.saveStagiaire(p), supprimer: compteService.removeStagiaire, libelle: "un stagiaire" },
  mentors: { lister: compteService.getMentors, enregistrer: (p) => compteService.saveMentor({ ...p, specialite: p.specialite ?? "" }), supprimer: compteService.removeMentor, libelle: "un mentor" },
  agents: { lister: compteService.getAgentsRH, enregistrer: (p) => compteService.saveAgentRH(p), supprimer: compteService.removeAgentRH, libelle: "un agent RH" },
};

function Liste({ kind }: { kind: Kind }) {
  const qc = useQueryClient();
  const isM = kind === "mentors";
  const { data = [], isLoading, isError, error, refetch } = useQuery<P[]>({ queryKey: [kind], queryFn: API[kind].lister });
  const [edit, setEdit] = useState<P | null>(null);
  const pg = usePagination(data);
  const save = useMutation({
    mutationFn: (p: P): Promise<unknown> => API[kind].enregistrer(p),
    onSuccess: () => { toast.success("Enregistré"); setEdit(null); void qc.invalidateQueries({ queryKey: [kind] }); },
    onError: (e: Error) => toast.error(e.message),
  });
  const del = useMutation({
    mutationFn: (id: number) => API[kind].supprimer(id),
    onSuccess: () => { toast.success("Supprimé"); void qc.invalidateQueries({ queryKey: [kind] }); },
    onError: (e: Error) => toast.error(e.message),
  });
  function submit() {
    if (!edit) return;
    if (!edit.nom.trim() || !edit.prenom.trim()) return toast.error("Nom et prénom obligatoires.");
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(edit.email)) return toast.error("Email invalide.");
    if (isM && !edit.specialite?.trim()) return toast.error("La spécialité est obligatoire.");
    save.mutate(edit);
    return undefined;
  }
  const fields: [keyof P, string][] = [["nom", "Nom"], ["prenom", "Prénom"], ["email", "Email"], ["telephone", "Téléphone"], ["adresse", "Adresse"], ...(isM ? [["specialite", "Spécialité"] as [keyof P, string]] : [])];
  return (
    <div className="mt-4">
      <div className="mb-3 flex justify-end"><Button onClick={() => setEdit({ ...vide, ...(isM ? { specialite: "" } : {}) })}><Plus className="h-4 w-4" /> Ajouter</Button></div>
      {isLoading ? <TableSkeleton /> : isError ? <ErrorState error={error} onRetry={() => void refetch()} /> : data.length === 0 ? <EmptyState title="Aucune personne" /> : (
        <div className="overflow-x-auto rounded-xl border bg-card shadow-card">
          <Table>
            <TableHeader><TableRow><TableHead>Nom</TableHead><TableHead>Email</TableHead><TableHead>Téléphone</TableHead>{isM && <TableHead>Spécialité</TableHead>}<TableHead className="text-right">Actions</TableHead></TableRow></TableHeader>
            <TableBody>
              {pg.slice.map((p) => (
                <TableRow key={p.id}>
                  <TableCell className="font-medium">{p.prenom} {p.nom}</TableCell><TableCell>{p.email}</TableCell><TableCell>{p.telephone}</TableCell>{isM && <TableCell>{p.specialite}</TableCell>}
                  <TableCell className="text-right">
                    <Button size="icon" variant="ghost" aria-label="Modifier" onClick={() => setEdit(p)}><Pencil className="h-4 w-4" /></Button>
                    <Button size="icon" variant="ghost" aria-label="Supprimer" onClick={() => { if (confirm("Supprimer cette personne ?") && p.id) del.mutate(p.id); }}><Trash2 className="h-4 w-4 text-destructive" /></Button>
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
          <DialogHeader><DialogTitle>{edit?.id ? "Modifier" : "Ajouter"} {API[kind].libelle}</DialogTitle></DialogHeader>
          {edit && <div className="grid gap-3 sm:grid-cols-2">{fields.map(([k, l]) => (
            <div key={k}><Label htmlFor={k}>{l}</Label><Input id={k} className="mt-1.5" value={String(edit[k] ?? "")} onChange={(e) => setEdit({ ...edit, [k]: e.target.value })} /></div>
          ))}</div>}
          <DialogFooter><Button variant="outline" onClick={() => setEdit(null)}>Annuler</Button><Button onClick={submit} disabled={save.isPending}>Enregistrer</Button></DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}

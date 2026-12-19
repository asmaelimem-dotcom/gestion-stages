import { useMemo, useState } from "react";
import { createFileRoute } from "@tanstack/react-router";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { KeyRound, Pencil, Plus, RotateCcw, Search, Trash2 } from "lucide-react";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Switch } from "@/components/ui/switch";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { EmptyState, ErrorState, PageHeader, Pager, TableSkeleton, usePagination } from "@/components/app/common";
import { pageHead } from "@/components/app/head";
import { compteService } from "@/services/compteService";
import { ROLE_LABELS, type CompteInput, type Role } from "@/types";

export const Route = createFileRoute("/admin/")({
  head: pageHead("Gestion des comptes", "Administration des comptes et des rôles de la plateforme."),
  component: Comptes,
});

const vide: CompteInput & { id?: number } = { login: "", mdp: "", role: "STAGIAIRE", nom: "", prenom: "", email: "", telephone: "", adresse: "" };

function Comptes() {
  const qc = useQueryClient();
  const { data = [], isLoading, isError, error, refetch } = useQuery({ queryKey: ["comptes"], queryFn: compteService.getAll });
  const [q, setQ] = useState("");
  const [f, setF] = useState<(CompteInput & { id?: number }) | null>(null);
  const filtered = useMemo(() => data.filter((c) => `${c.login} ${c.utilisateur.nom} ${c.utilisateur.prenom}`.toLowerCase().includes(q.toLowerCase())), [data, q]);
  const pg = usePagination(filtered);
  const refresh = () => void qc.invalidateQueries({ queryKey: ["comptes"] });
  const onErr = (e: Error) => toast.error(e.message);

  const save = useMutation({ mutationFn: (x: CompteInput & { id?: number }) => (x.id ? compteService.update(x.id, x) : compteService.create(x)), onSuccess: () => { toast.success("Compte enregistré"); setF(null); refresh(); }, onError: onErr });
  const actif = useMutation({ mutationFn: (x: { id: number; actif: boolean }) => compteService.setActif(x.id, x.actif), onSuccess: (c) => { toast.success(c.actif ? "Compte activé" : "Compte désactivé"); refresh(); }, onError: onErr });
  const reset = useMutation({ mutationFn: compteService.resetMotDePasse, onSuccess: (r) => toast.success("Mot de passe réinitialisé", { description: `Mot de passe temporaire : ${r.motDePasseTemporaire}`, duration: 10000 }), onError: onErr });
  const del = useMutation({ mutationFn: compteService.remove, onSuccess: () => { toast.success("Compte supprimé"); refresh(); }, onError: onErr });

  function submit() {
    if (!f) return;
    if (!/^[a-z0-9._@-]{3,}$/i.test(f.login)) return toast.error("Login : 3 caractères minimum, sans espace (une adresse e-mail convient).");
    if (!f.id && (f.mdp ?? "").length < 6) return toast.error("Le mot de passe doit contenir au moins 6 caractères.");
    if (!f.nom.trim() || !f.prenom.trim()) return toast.error("Nom et prénom obligatoires.");
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(f.email)) return toast.error("Email invalide.");
    save.mutate(f);
    return undefined;
  }
  const txt = (k: "login" | "nom" | "prenom" | "email" | "telephone" | "adresse", l: string) => f && <div><Label htmlFor={k}>{l}</Label><Input id={k} className="mt-1.5" value={f[k]} onChange={(e) => setF({ ...f, [k]: e.target.value })} /></div>;

  return (
    <div>
      <PageHeader title="Comptes utilisateurs" description="Créez des comptes, attribuez les rôles et gérez les accès." actions={<Button onClick={() => setF({ ...vide })}><Plus className="h-4 w-4" /> Nouveau compte</Button>} />
      <div className="relative mb-4 max-w-sm"><Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" /><Input className="pl-9" placeholder="Rechercher…" value={q} onChange={(e) => setQ(e.target.value)} /></div>
      {isLoading ? <TableSkeleton /> : isError ? <ErrorState error={error} onRetry={() => void refetch()} /> : filtered.length === 0 ? <EmptyState icon={KeyRound} title="Aucun compte" /> : (
        <div className="overflow-x-auto rounded-xl border bg-card shadow-card">
          <Table>
            <TableHeader><TableRow><TableHead>Login</TableHead><TableHead>Utilisateur</TableHead><TableHead>Rôle</TableHead><TableHead>Actif</TableHead><TableHead className="text-right">Actions</TableHead></TableRow></TableHeader>
            <TableBody>
              {pg.slice.map((c) => (
                <TableRow key={c.id}>
                  <TableCell className="font-mono">{c.login}</TableCell>
                  <TableCell><p className="font-medium">{c.utilisateur.prenom} {c.utilisateur.nom}</p><p className="text-xs text-muted-foreground">{c.utilisateur.email}</p></TableCell>
                  <TableCell><Badge variant={c.role === "ADMIN" ? "default" : c.role === "RESPONSABLE_RH" ? "accent" : "secondary"}>{ROLE_LABELS[c.role]}</Badge></TableCell>
                  <TableCell><Switch checked={c.actif} onCheckedChange={(v) => actif.mutate({ id: c.id, actif: v })} aria-label="Activer le compte" /></TableCell>
                  <TableCell className="whitespace-nowrap text-right">
                    <Button size="icon" variant="ghost" aria-label="Modifier" onClick={() => setF({ ...c.utilisateur, id: c.id, login: c.login, role: c.role })}><Pencil className="h-4 w-4" /></Button>
                    <Button size="icon" variant="ghost" aria-label="Réinitialiser le mot de passe" onClick={() => reset.mutate(c.id)}><RotateCcw className="h-4 w-4" /></Button>
                    <Button size="icon" variant="ghost" aria-label="Supprimer" onClick={() => { if (confirm(`Supprimer le compte ${c.login} ?`)) del.mutate(c.id); }}><Trash2 className="h-4 w-4 text-destructive" /></Button>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
          <div className="px-4 pb-3"><Pager {...pg} /></div>
        </div>
      )}
      <Dialog open={!!f} onOpenChange={(o) => !o && setF(null)}>
        <DialogContent className="max-w-xl">
          <DialogHeader><DialogTitle>{f?.id ? "Modifier le compte" : "Nouveau compte"}</DialogTitle></DialogHeader>
          {f && (
            <div className="grid gap-3 sm:grid-cols-2">
              {txt("login", "Login")}
              {!f.id ? <div><Label htmlFor="mdp">Mot de passe</Label><Input id="mdp" type="password" className="mt-1.5" value={f.mdp ?? ""} onChange={(e) => setF({ ...f, mdp: e.target.value })} /></div> : <div />}
              <div className="sm:col-span-2"><Label>Rôle</Label>
                <Select value={f.role} onValueChange={(v) => setF({ ...f, role: v as Role })}><SelectTrigger className="mt-1.5"><SelectValue /></SelectTrigger>
                  <SelectContent>{(Object.keys(ROLE_LABELS) as Role[]).map((r) => <SelectItem key={r} value={r}>{ROLE_LABELS[r]}</SelectItem>)}</SelectContent></Select>
              </div>
              {txt("nom", "Nom")}{txt("prenom", "Prénom")}{txt("email", "Email")}{txt("telephone", "Téléphone")}
              <div className="sm:col-span-2">{txt("adresse", "Adresse")}</div>
            </div>
          )}
          <DialogFooter><Button variant="outline" onClick={() => setF(null)}>Annuler</Button><Button onClick={submit} disabled={save.isPending}>Enregistrer</Button></DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}

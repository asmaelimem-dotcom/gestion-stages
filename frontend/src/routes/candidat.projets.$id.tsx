import { useState, type FormEvent } from "react";
import { createFileRoute, Link, useNavigate } from "@tanstack/react-router";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { ArrowLeft, CheckCircle2, Loader2, Lock } from "lucide-react";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Checkbox } from "@/components/ui/checkbox";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Skeleton } from "@/components/ui/skeleton";
import { ErrorState, FieldError, formatDate } from "@/components/app/common";
import { pageHead } from "@/components/app/head";
import { useAuth } from "@/context/AuthContext";
import { projetService } from "@/services/projetService";
import { competenceService } from "@/services/competenceService";
import { candidatureService } from "@/services/candidatureService";
import { dateLimiteDepassee } from "@/lib/rules";
import { NIVEAU_LABELS, type Niveau } from "@/types";

export const Route = createFileRoute("/candidat/projets/$id")({
  head: pageHead("Détail du projet", "Détail d'un projet de stage DevTec et formulaire de candidature."),
  component: Detail,
});

type Errors = Partial<Record<"nom" | "prenom" | "adresse" | "email" | "telephone" | "niveau" | "competences" | "cv", string>>;

function Detail() {
  const { id } = Route.useParams();
  const { session } = useAuth();
  const navigate = useNavigate();
  const qc = useQueryClient();
  const { data: p, isLoading, isError, error, refetch } = useQuery({ queryKey: ["projet", id], queryFn: () => projetService.getById(Number(id)) });
  const { data: comps = [] } = useQuery({ queryKey: ["competences"], queryFn: competenceService.getAll });
  const u = session?.utilisateur;
  const [f, setF] = useState({ nom: u?.nom ?? "", prenom: u?.prenom ?? "", adresse: u?.adresse ?? "", email: u?.email ?? "", telephone: u?.telephone ?? "", niveau: "" as Niveau | "", competences: [] as number[] });
  const [cv, setCv] = useState<File | null>(null);
  const [errors, setErrors] = useState<Errors>({});

  const mut = useMutation({
    mutationFn: candidatureService.soumettre,
    onSuccess: (c) => {
      void qc.invalidateQueries({ queryKey: ["mes-candidatures"] });
      if (session?.role === "STAGIAIRE") {
        toast.success("Candidature envoyée !", { description: "Vous pouvez suivre son statut dans « Mes candidatures »." });
        void navigate({ to: "/stagiaire/candidatures" });
      } else {
        // Candidat sans compte : le service RH lui répondra par e-mail.
        toast.success("Candidature envoyée !", { description: `Le service RH vous répondra à l'adresse ${c.email}.`, duration: 8000 });
        void navigate({ to: "/candidat" });
      }
    },
    onError: (e: Error) => toast.error(e.message),
  });

  if (isError) return <ErrorState error={error} onRetry={() => void refetch()} />;
  if (isLoading || !p) return <div className="space-y-4"><Skeleton className="h-8 w-2/3" /><Skeleton className="h-64 w-full" /></div>;
  const ferme = dateLimiteDepassee(p);

  function submit(e: FormEvent) {
    e.preventDefault();
    const er: Errors = {};
    if (f.nom.trim().length < 2) er.nom = "Le nom est obligatoire.";
    if (f.prenom.trim().length < 2) er.prenom = "Le prénom est obligatoire.";
    if (!f.adresse.trim()) er.adresse = "L'adresse est obligatoire.";
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(f.email)) er.email = "Adresse email invalide.";
    if (!/^\+?[\d\s]{8,15}$/.test(f.telephone)) er.telephone = "Numéro invalide (8 à 15 chiffres).";
    if (!f.niveau) er.niveau = "Choisissez votre niveau d'études.";
    if (f.competences.length === 0) er.competences = "Sélectionnez au moins une compétence.";
    if (!cv) er.cv = "Joignez votre CV (PDF).";
    else if (cv.size > 5 * 1024 * 1024) er.cv = "Le CV ne doit pas dépasser 5 Mo.";
    setErrors(er);
    if (Object.keys(er).length || !p || !cv || !f.niveau) return;
    mut.mutate({ nomCandidate: f.nom.trim(), prenom: f.prenom.trim(), adresse: f.adresse.trim(), email: f.email.trim(), telephone: f.telephone.trim(), niveau: f.niveau, competenceIds: f.competences, cvNom: cv.name, projetId: p.id });
  }

  const field = (k: "nom" | "prenom" | "adresse" | "email" | "telephone", label: string, type = "text") => (
    <div>
      <Label htmlFor={k}>{label}</Label>
      <Input id={k} type={type} className="mt-1.5" value={f[k]} onChange={(e) => setF({ ...f, [k]: e.target.value })} aria-invalid={!!errors[k]} />
      <FieldError msg={errors[k]} />
    </div>
  );

  return (
    <div className="space-y-6">
      <Link to="/candidat" className="inline-flex items-center gap-1 text-sm text-muted-foreground hover:text-foreground"><ArrowLeft className="h-4 w-4" /> Retour au catalogue</Link>
      <div className="grid gap-6 lg:grid-cols-[1fr_420px]">
        <section className="rounded-xl border bg-card p-6 shadow-card">
          <div className="flex flex-wrap gap-1.5">{p.niveauxEtudes.map((n) => <Badge key={n.id} variant="secondary">{NIVEAU_LABELS[n.niveau]}</Badge>)}</div>
          <h1 className="mt-3 text-2xl font-semibold">{p.titre}</h1>
          {p.description && <p className="mt-2 text-muted-foreground">{p.description}</p>}
          <dl className="mt-6 grid gap-4 sm:grid-cols-3 text-sm">
            <div><dt className="text-muted-foreground">Période</dt><dd className="font-medium">{formatDate(p.dateDebut)} → {formatDate(p.dateFin)}</dd></div>
            <div><dt className="text-muted-foreground">Durée</dt><dd className="font-medium">{p.duree} mois</dd></div>
            <div><dt className="text-muted-foreground">Mentor</dt><dd className="font-medium">{p.mentor ? `${p.mentor.prenom} ${p.mentor.nom}` : "À définir"}</dd>{p.mentor && <dd className="text-xs text-muted-foreground">{p.mentor.specialite}</dd>}</div>
          </dl>
          <h2 className="mt-8 text-lg font-semibold">Objectifs</h2>
          <ul className="mt-2 space-y-2">{p.objectifs.map((o) => <li key={o} className="flex gap-2 text-sm"><CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0 text-accent" />{o}</li>)}</ul>
          <h2 className="mt-8 text-lg font-semibold">Compétences requises</h2>
          <div className="mt-3 space-y-2">
            {p.competencesRequises.map((c) => (
              <div key={c.competence.id} className="flex items-center gap-3 text-sm">
                <span className="w-36">{c.competence.libelle}</span>
                <div className="flex gap-1">{[1, 2, 3, 4, 5].map((i) => <span key={i} className={`h-2 w-6 rounded-full ${i <= c.poids ? "bg-accent" : "bg-muted"}`} />)}</div>
              </div>
            ))}
          </div>
        </section>

        <section className="rounded-xl border bg-card p-6 shadow-card">
          <h2 className="text-lg font-semibold">Soumettre une candidature</h2>
          {p.dateLimite && <p className="mt-1 text-sm text-muted-foreground">Date limite : {formatDate(p.dateLimite)}</p>}
          {ferme ? (
            <div className="mt-6 flex flex-col items-center rounded-lg bg-muted p-6 text-center">
              <Lock className="h-8 w-8 text-muted-foreground" />
              <p className="mt-3 font-medium">Candidatures clôturées</p>
              <p className="mt-1 text-sm text-muted-foreground">La date limite de dépôt est dépassée pour ce projet.</p>
            </div>
          ) : (
            <form onSubmit={submit} noValidate className="mt-5 space-y-4">
              <div className="grid grid-cols-2 gap-3">{field("nom", "Nom")}{field("prenom", "Prénom")}</div>
              {field("adresse", "Adresse")}
              {field("email", "Email", "email")}
              {field("telephone", "Téléphone", "tel")}
              <div>
                <Label>Niveau d'études</Label>
                <Select value={f.niveau} onValueChange={(v) => setF({ ...f, niveau: v as Niveau })}>
                  <SelectTrigger className="mt-1.5" aria-invalid={!!errors.niveau}><SelectValue placeholder="Choisir…" /></SelectTrigger>
                  <SelectContent>{(Object.keys(NIVEAU_LABELS) as Niveau[]).map((n) => <SelectItem key={n} value={n}>{NIVEAU_LABELS[n]}</SelectItem>)}</SelectContent>
                </Select>
                <FieldError msg={errors.niveau} />
              </div>
              <div>
                <Label>Compétences</Label>
                <div className="mt-2 grid grid-cols-2 gap-2 rounded-md border p-3">
                  {comps.map((c) => (
                    <label key={c.id} className="flex items-center gap-2 text-sm">
                      <Checkbox checked={f.competences.includes(c.id)} onCheckedChange={(v) => setF({ ...f, competences: v ? [...f.competences, c.id] : f.competences.filter((x) => x !== c.id) })} />
                      {c.libelle}
                    </label>
                  ))}
                </div>
                <FieldError msg={errors.competences} />
              </div>
              <div>
                <Label htmlFor="cv">CV (PDF, 5 Mo max)</Label>
                <Input id="cv" type="file" accept="application/pdf" className="mt-1.5" onChange={(e) => setCv(e.target.files?.[0] ?? null)} />
                <FieldError msg={errors.cv} />
              </div>
              <Button type="submit" className="w-full" disabled={mut.isPending}>{mut.isPending && <Loader2 className="h-4 w-4 animate-spin" />} Envoyer ma candidature</Button>
            </form>
          )}
        </section>
      </div>
    </div>
  );
}

import { useEffect, useState, type FormEvent } from "react";
import { Link, useNavigate } from "@tanstack/react-router";
import { toast } from "sonner";
import { GraduationCap, Loader2, Search } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { ESPACE_PAR_ROLE, useAuth } from "@/context/AuthContext";
import { authService } from "@/services/authService";
import { DEMO_ACCOUNTS, DEMO_MODE, ROLES_PLATEFORME } from "@/config/demoAccounts";

export function LoginPage() {
  const { login, session, ready } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ login: "", mdp: "" });
  const [err, setErr] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);
  const [oubli, setOubli] = useState<{ login: string; envoi: boolean } | null>(null);

  /** Clic sur un rôle : PRÉREMPLIT le formulaire (mode démo uniquement). La connexion reste un clic sur « Se connecter ». */
  function preremplir(role: string) {
    const compte = DEMO_ACCOUNTS.find((d) => d.role === role);
    if (compte) { setForm({ login: compte.login, mdp: compte.mdp }); setErr(null); }
  }

  async function envoyerOubli() {
    if (!oubli || !oubli.login.trim()) { toast.error("Saisissez votre identifiant."); return; }
    setOubli({ ...oubli, envoi: true });
    try {
      const r = await authService.motDePasseOublie(oubli.login.trim());
      toast.success(r.message);
      setOubli(null);
    } catch (e) {
      toast.error(e instanceof Error ? e.message : "Envoi impossible.");
      setOubli({ ...oubli, envoi: false });
    }
  }

  useEffect(() => {
    if (ready && session) void navigate({ to: ESPACE_PAR_ROLE[session.role], replace: true });
  }, [ready, session, navigate]);

  async function submit(e: FormEvent) {
    e.preventDefault();
    if (!form.login.trim() || !form.mdp) { setErr("Veuillez saisir votre identifiant et votre mot de passe."); return; }
    setErr(null); setLoading(true);
    try {
      const res = await login(form.login.trim(), form.mdp);
      toast.success(`Bienvenue ${res.utilisateur.prenom} !`);
      void navigate({ to: ESPACE_PAR_ROLE[res.role], replace: true });
    } catch (e) {
      setErr(e instanceof Error ? e.message : "Connexion impossible.");
    } finally { setLoading(false); }
  }

  return (
    <div className="grid min-h-screen lg:grid-cols-2">
      <div className="relative hidden flex-col justify-between overflow-hidden bg-hero p-12 text-primary-foreground lg:flex">
        <div className="flex items-center gap-3">
          <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-accent text-accent-foreground"><GraduationCap className="h-5 w-5" /></div>
          <span className="font-display text-xl font-semibold">DevTec</span>
        </div>
        <div className="max-w-md">
          <h1 className="text-4xl font-semibold leading-tight">Des stages qui font grandir les talents.</h1>
          <p className="mt-4 text-primary-foreground/80">Catalogue des projets, candidatures, conventions et suivi des stagiaires — réunis sur une seule plateforme.</p>
        </div>
        <p className="text-sm text-primary-foreground/60">© 2026 DevTec</p>
        <div className="pointer-events-none absolute -right-24 -bottom-24 h-96 w-96 rounded-full border-[40px] border-accent/30" />
      </div>
      <div className="flex items-center justify-center p-6">
        <form onSubmit={submit} className="w-full max-w-sm space-y-5" noValidate>
          <div>
            <h2 className="text-2xl font-semibold">Connexion</h2>
            <p className="mt-1 text-sm text-muted-foreground">Accédez à votre espace DevTec.</p>
          </div>
          <div className="space-y-1.5">
            <Label htmlFor="login">Identifiant</Label>
            <Input id="login" autoComplete="username" value={form.login} onChange={(e) => setForm({ ...form, login: e.target.value })} />
          </div>
          <div className="space-y-1.5">
            <Label htmlFor="mdp">Mot de passe</Label>
            <Input id="mdp" type="password" autoComplete="current-password" value={form.mdp} onChange={(e) => setForm({ ...form, mdp: e.target.value })} />
          </div>
          {err && <p role="alert" className="rounded-md bg-destructive-soft px-3 py-2 text-sm text-destructive">{err}</p>}
          <Button type="submit" className="w-full" disabled={loading}>
            {loading && <Loader2 className="h-4 w-4 animate-spin" />} Se connecter
          </Button>
          <div className="flex items-center justify-between text-sm">
            <button type="button" className="text-muted-foreground underline-offset-4 hover:text-foreground hover:underline" onClick={() => setOubli({ login: form.login, envoi: false })}>Mot de passe oublié ?</button>
            <Link to="/candidat" className="inline-flex items-center gap-1 text-muted-foreground underline-offset-4 hover:text-foreground hover:underline"><Search className="h-3.5 w-3.5" /> Catalogue des stages</Link>
          </div>
          <div className="rounded-lg border bg-muted p-3 text-xs text-muted-foreground">
            <p className="mb-2 font-medium text-foreground">Votre accès à la plateforme dépend du rôle qui vous a été attribué</p>
            <div className="flex flex-wrap gap-2">
              {ROLES_PLATEFORME.map((r) => (
                DEMO_MODE
                  ? <Button key={r.role} type="button" size="sm" variant="outline" onClick={() => preremplir(r.role)}>{r.label}</Button>
                  : <span key={r.role} className="rounded-md border bg-card px-2.5 py-1">{r.label}</span>
              ))}
            </div>
            {DEMO_MODE && <p className="mt-2">Mode démonstration : cliquez sur un rôle pour préremplir le formulaire, puis sur « Se connecter ».</p>}
          </div>
        </form>
      </div>
      <Dialog open={!!oubli} onOpenChange={(o) => !o && setOubli(null)}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Mot de passe oublié</DialogTitle>
            <DialogDescription>Indiquez votre identifiant : si un compte existe, vous recevrez un e-mail.</DialogDescription>
          </DialogHeader>
          <div className="space-y-1.5">
            <Label htmlFor="oubli">Identifiant</Label>
            <Input id="oubli" value={oubli?.login ?? ""} onChange={(e) => oubli && setOubli({ ...oubli, login: e.target.value })} />
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setOubli(null)}>Annuler</Button>
            <Button onClick={() => void envoyerOubli()} disabled={oubli?.envoi}>{oubli?.envoi && <Loader2 className="h-4 w-4 animate-spin" />} Envoyer</Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}

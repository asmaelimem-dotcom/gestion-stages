import { createFileRoute, Link } from "@tanstack/react-router";
import { ShieldAlert } from "lucide-react";
import { Button } from "@/components/ui/button";

export const Route = createFileRoute("/403")({
  head: () => ({
    meta: [
      { title: "Accès refusé — DevTec" },
      { name: "description", content: "Vous n'avez pas les droits pour accéder à cette page." },
      { property: "og:title", content: "Accès refusé — DevTec" },
      { property: "og:description", content: "Accès non autorisé." },
      { property: "og:type", content: "website" },
      { name: "twitter:card", content: "summary" },
      { name: "robots", content: "noindex" },
    ],
  }),
  component: Forbidden,
});

function Forbidden() {
  return (
    <div className="flex min-h-screen items-center justify-center p-6">
      <div className="max-w-md text-center">
        <div className="mx-auto mb-4 flex h-16 w-16 items-center justify-center rounded-full bg-destructive-soft text-destructive"><ShieldAlert className="h-8 w-8" /></div>
        <p className="font-display text-6xl font-bold text-primary">403</p>
        <h1 className="mt-2 text-xl font-semibold">Accès refusé</h1>
        <p className="mt-2 text-sm text-muted-foreground">Votre rôle ne permet pas d'accéder à cet espace.</p>
        <Button asChild className="mt-6"><Link to="/login">Retour à mon espace</Link></Button>
      </div>
    </div>
  );
}

import { createFileRoute } from "@tanstack/react-router";
import { LoginPage } from "@/components/app/LoginPage";

export const Route = createFileRoute("/login")({
  head: () => ({
    meta: [
      { title: "Connexion — DevTec Stages" },
      { name: "description", content: "Connexion à votre espace candidat, RH, mentor ou administrateur." },
      { property: "og:title", content: "Connexion — DevTec Stages" },
      { property: "og:description", content: "Connexion à la plateforme DevTec de gestion des stages." },
      { property: "og:type", content: "website" },
      { name: "twitter:card", content: "summary" },
    ],
  }),
  component: LoginPage,
});

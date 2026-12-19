import { createFileRoute } from "@tanstack/react-router";
import { LoginPage } from "@/components/app/LoginPage";

export const Route = createFileRoute("/")({
  head: () => ({
    meta: [
      { title: "DevTec — Gestion des stages" },
      { name: "description", content: "Connectez-vous à la plateforme DevTec de gestion des stages." },
      { property: "og:title", content: "DevTec — Gestion des stages" },
      { property: "og:description", content: "Catalogue des stages, candidatures et conventions DevTec." },
      { property: "og:type", content: "website" },
      { name: "twitter:card", content: "summary" },
    ],
  }),
  component: LoginPage,
});

import { createFileRoute } from "@tanstack/react-router";
import { Search } from "lucide-react";
import { RoleLayout, type NavItem } from "@/components/app/RoleLayout";

export const Route = createFileRoute("/candidat")({
  ssr: false,
  head: () => ({
    meta: [
      { title: "Catalogue des stages — DevTec" },
      { name: "description", content: "Espace candidat de la plateforme DevTec de gestion des stages." },
      { property: "og:title", content: "Espace candidat — DevTec Stages" },
      { property: "og:description", content: "Espace candidat de la plateforme DevTec." },
      { property: "og:type", content: "website" },
      { name: "twitter:card", content: "summary" },
    ],
  }),
  component: Layout,
});

function Layout() {
  // Espace PUBLIC : un candidat sans compte consulte le catalogue et dépose sa candidature.
  const items: NavItem[] = [{ title: "Catalogue des stages", url: "/candidat", icon: Search, exact: true }];
  return <RoleLayout role={null} items={items} />;
}

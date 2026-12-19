import { createFileRoute } from "@tanstack/react-router";
import { FolderKanban, Users } from "lucide-react";
import { RoleLayout, type NavItem } from "@/components/app/RoleLayout";

export const Route = createFileRoute("/mentor")({
  ssr: false,
  head: () => ({
    meta: [
      { title: "Espace mentor — DevTec Stages" },
      { name: "description", content: "Espace mentor de la plateforme DevTec de gestion des stages." },
      { property: "og:title", content: "Espace mentor — DevTec Stages" },
      { property: "og:description", content: "Espace mentor de la plateforme DevTec." },
      { property: "og:type", content: "website" },
      { name: "twitter:card", content: "summary" },
    ],
  }),
  component: Layout,
});

function Layout() {
  const items: NavItem[] = [{ title: "Mes projets", url: "/mentor", icon: FolderKanban, exact: true }, { title: "Mes stagiaires", url: "/mentor/stagiaires", icon: Users }];
  return <RoleLayout role="MENTOR" items={items} />;
}

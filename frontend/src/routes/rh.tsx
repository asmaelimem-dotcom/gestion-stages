import { createFileRoute } from "@tanstack/react-router";
import { LayoutDashboard, FolderKanban, Users, FileSignature, UserCog, Tags } from "lucide-react";
import { RoleLayout, type NavItem } from "@/components/app/RoleLayout";

export const Route = createFileRoute("/rh")({
  ssr: false,
  head: () => ({
    meta: [
      { title: "Espace RH — DevTec Stages" },
      { name: "description", content: "Espace RH de la plateforme DevTec de gestion des stages." },
      { property: "og:title", content: "Espace RH — DevTec Stages" },
      { property: "og:description", content: "Espace RH de la plateforme DevTec." },
      { property: "og:type", content: "website" },
      { name: "twitter:card", content: "summary" },
    ],
  }),
  component: Layout,
});

function Layout() {
  const items: NavItem[] = [{ title: "Tableau de bord", url: "/rh", icon: LayoutDashboard, exact: true }, { title: "Projets", url: "/rh/projets", icon: FolderKanban }, { title: "Candidatures", url: "/rh/candidatures", icon: Users }, { title: "Conventions", url: "/rh/conventions", icon: FileSignature }, { title: "Stagiaires & mentors", url: "/rh/personnes", icon: UserCog }, { title: "Compétences", url: "/rh/competences", icon: Tags }];
  return <RoleLayout role="RESPONSABLE_RH" items={items} />;
}

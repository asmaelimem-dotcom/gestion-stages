import { createFileRoute } from "@tanstack/react-router";
import { Briefcase, FileSignature, FileText } from "lucide-react";
import { RoleLayout, type NavItem } from "@/components/app/RoleLayout";

export const Route = createFileRoute("/stagiaire")({
  ssr: false,
  head: () => ({
    meta: [
      { title: "Espace stagiaire — DevTec Stages" },
      { name: "description", content: "Espace stagiaire : stage, projet, tâches et convention." },
      { property: "og:title", content: "Espace stagiaire — DevTec Stages" },
      { property: "og:description", content: "Espace stagiaire de la plateforme DevTec." },
      { property: "og:type", content: "website" },
      { name: "twitter:card", content: "summary" },
    ],
  }),
  component: Layout,
});

function Layout() {
  const items: NavItem[] = [
    { title: "Mon stage", url: "/stagiaire", icon: Briefcase, exact: true },
    { title: "Ma convention", url: "/stagiaire/convention", icon: FileSignature },
    { title: "Mes candidatures", url: "/stagiaire/candidatures", icon: FileText },
  ];
  return <RoleLayout role="STAGIAIRE" items={items} />;
}

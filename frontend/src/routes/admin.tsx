import { createFileRoute } from "@tanstack/react-router";
import { KeyRound } from "lucide-react";
import { RoleLayout, type NavItem } from "@/components/app/RoleLayout";

export const Route = createFileRoute("/admin")({
  ssr: false,
  head: () => ({
    meta: [
      { title: "Administration — DevTec Stages" },
      { name: "description", content: "Administration de la plateforme DevTec de gestion des stages." },
      { property: "og:title", content: "Administration — DevTec Stages" },
      { property: "og:description", content: "Administration de la plateforme DevTec." },
      { property: "og:type", content: "website" },
      { name: "twitter:card", content: "summary" },
    ],
  }),
  component: Layout,
});

function Layout() {
  const items: NavItem[] = [{ title: "Comptes", url: "/admin", icon: KeyRound, exact: true }];
  return <RoleLayout role="ADMIN" items={items} />;
}

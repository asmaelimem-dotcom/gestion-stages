import { createFileRoute, Outlet } from "@tanstack/react-router";
import { pageHead } from "@/components/app/head";

export const Route = createFileRoute("/rh/conventions")({
  head: pageHead("Conventions de stage", "Gestion des conventions de stage DevTec."),
  component: () => <Outlet />,
});

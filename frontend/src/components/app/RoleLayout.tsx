import { useEffect, type ReactNode } from "react";
import { Link, Outlet, useNavigate, useRouterState } from "@tanstack/react-router";
import type { LucideIcon } from "lucide-react";
import { GraduationCap, LogIn, LogOut } from "lucide-react";
import {
  Sidebar, SidebarContent, SidebarFooter, SidebarGroup, SidebarGroupContent, SidebarGroupLabel, SidebarHeader,
  SidebarMenu, SidebarMenuButton, SidebarMenuItem, SidebarProvider, SidebarTrigger,
} from "@/components/ui/sidebar";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { useAuth } from "@/context/AuthContext";
import type { Role } from "@/types";
import { ROLE_LABELS } from "@/types";

export interface NavItem { title: string; url: string; icon: LucideIcon; exact?: boolean }

/**
 * Mise en page d'un espace. role = rôle exigé (garde côté client : simple confort d'affichage,
 * la vraie sécurité est faite par le backend qui renvoie 401/403).
 * role = null → espace PUBLIC (catalogue des stages pour un candidat sans compte).
 */
export function RoleLayout({ role, items }: { role: Role | null; items: NavItem[] }) {
  const { session, ready, logout } = useAuth();
  const navigate = useNavigate();
  const path = useRouterState({ select: (s) => s.location.pathname });
  const estPublic = role === null;

  useEffect(() => {
    if (!ready || estPublic) return;
    if (!session) void navigate({ to: "/login", replace: true });
    else if (session.role !== role) void navigate({ to: "/403", replace: true });
  }, [ready, session, role, estPublic, navigate]);

  if (!ready || (!estPublic && (!session || session.role !== role))) {
    return <div className="p-8"><Skeleton className="h-10 w-64" /><Skeleton className="mt-6 h-64 w-full" /></div>;
  }

  const isActive = (i: NavItem) => (i.exact ? path === i.url || path === i.url + "/" : path.startsWith(i.url));
  const u = session?.utilisateur ?? null;
  const libelleEspace = role ? ROLE_LABELS[role] : "candidat";

  return (
    <SidebarProvider>
      <div className="flex min-h-screen w-full">
        <Sidebar collapsible="icon" className="no-print">
          <SidebarHeader>
            <div className="flex items-center gap-2 px-2 py-3">
              <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-lg bg-sidebar-primary text-sidebar-primary-foreground">
                <GraduationCap className="h-5 w-5" />
              </div>
              <div className="leading-tight group-data-[collapsible=icon]:hidden">
                <p className="font-display text-base font-semibold text-sidebar-accent-foreground">DevTec</p>
                <p className="text-xs text-sidebar-foreground/70">Gestion des stages</p>
              </div>
            </div>
          </SidebarHeader>
          <SidebarContent>
            <SidebarGroup>
              <SidebarGroupLabel>Espace {libelleEspace}</SidebarGroupLabel>
              <SidebarGroupContent>
                <SidebarMenu>
                  {items.map((i) => (
                    <SidebarMenuItem key={i.url}>
                      <SidebarMenuButton asChild isActive={isActive(i)} tooltip={i.title}>
                        <Link to={i.url}><i.icon className="h-4 w-4" /><span>{i.title}</span></Link>
                      </SidebarMenuButton>
                    </SidebarMenuItem>
                  ))}
                </SidebarMenu>
              </SidebarGroupContent>
            </SidebarGroup>
          </SidebarContent>
          <SidebarFooter>
            <SidebarMenu>
              <SidebarMenuItem>
                {session ? (
                  <SidebarMenuButton tooltip="Déconnexion" onClick={() => { logout(); void navigate({ to: "/login", replace: true }); }}>
                    <LogOut className="h-4 w-4" /><span>Déconnexion</span>
                  </SidebarMenuButton>
                ) : (
                  <SidebarMenuButton tooltip="Se connecter" onClick={() => void navigate({ to: "/login" })}>
                    <LogIn className="h-4 w-4" /><span>Se connecter</span>
                  </SidebarMenuButton>
                )}
              </SidebarMenuItem>
            </SidebarMenu>
          </SidebarFooter>
        </Sidebar>
        <div className="flex min-w-0 flex-1 flex-col">
          <header className="no-print sticky top-0 z-10 flex h-14 items-center gap-3 border-b bg-card/90 px-4 backdrop-blur">
            <SidebarTrigger />
            {u && session ? (
              <div className="ml-auto flex items-center gap-3">
                <div className="text-right leading-tight">
                  <p className="text-sm font-medium">{u.prenom} {u.nom}</p>
                  <p className="text-xs text-muted-foreground">{ROLE_LABELS[session.role]}</p>
                </div>
                <div className="flex h-9 w-9 items-center justify-center rounded-full bg-primary text-sm font-semibold text-primary-foreground">
                  {u.prenom[0]}{u.nom[0]}
                </div>
              </div>
            ) : (
              <div className="ml-auto"><Button asChild size="sm" variant="outline"><Link to="/login">Se connecter</Link></Button></div>
            )}
          </header>
          <main className="flex-1 p-4 md:p-8"><Outlet /></main>
        </div>
      </div>
    </SidebarProvider>
  );
}

export function Section({ children }: { children: ReactNode }) {
  return <div className="rounded-xl border bg-card p-4 shadow-card">{children}</div>;
}

export function LogoutButton() {
  const { logout } = useAuth();
  return <Button variant="ghost" onClick={logout}>Déconnexion</Button>;
}

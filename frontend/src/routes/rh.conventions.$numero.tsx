import { createFileRoute, Link } from "@tanstack/react-router";
import { useQuery } from "@tanstack/react-query";
import { ArrowLeft, Printer } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { ErrorState } from "@/components/app/common";
import { ConventionDocument } from "@/components/app/ConventionDocument";
import { pageHead } from "@/components/app/head";
import { conventionService } from "@/services/conventionService";

export const Route = createFileRoute("/rh/conventions/$numero")({
  head: pageHead("Aperçu de convention", "Aperçu imprimable d'une convention de stage DevTec."),
  component: Apercu,
});

function Apercu() {
  const { numero } = Route.useParams();
  const { data: c, isLoading, isError, error, refetch } = useQuery({ queryKey: ["convention", numero], queryFn: () => conventionService.getByNumero(numero) });
  if (isError) return <ErrorState error={error} onRetry={() => void refetch()} />;
  if (isLoading || !c) return <Skeleton className="mx-auto h-[800px] max-w-3xl" />;
  return (
    <div>
      <div className="no-print mb-4 flex items-center justify-between">
        <Link to="/rh/conventions" className="inline-flex items-center gap-1 text-sm text-muted-foreground hover:text-foreground"><ArrowLeft className="h-4 w-4" /> Conventions</Link>
        <Button onClick={() => window.print()}><Printer className="h-4 w-4" /> Imprimer / Exporter en PDF</Button>
      </div>
      <ConventionDocument c={c} />
    </div>
  );
}

import { createFileRoute } from "@tanstack/react-router";
import { useQuery } from "@tanstack/react-query";
import { FileSignature, Printer } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { EmptyState, ErrorState, PageHeader } from "@/components/app/common";
import { ConventionDocument } from "@/components/app/ConventionDocument";
import { pageHead } from "@/components/app/head";
import { stagiaireService } from "@/services/stagiaireService";

export const Route = createFileRoute("/stagiaire/convention")({
  head: pageHead("Ma convention", "Votre convention de stage DevTec."),
  component: MaConvention,
});

function MaConvention() {
  const { data, isLoading, isError, error, refetch } = useQuery({ queryKey: ["mon-stage"], queryFn: stagiaireService.monStage });
  if (isLoading) return <Skeleton className="mx-auto h-[800px] max-w-3xl" />;
  if (isError) return <ErrorState error={error} onRetry={() => void refetch()} />;
  if (!data?.convention) {
    return (
      <div>
        <PageHeader title="Ma convention" />
        <EmptyState icon={FileSignature} title="Convention non disponible" description="Le service RH génère la convention après l'acceptation de votre candidature." />
      </div>
    );
  }
  return (
    <div>
      <div className="no-print mb-4 flex justify-end">
        <Button onClick={() => window.print()}><Printer className="h-4 w-4" /> Imprimer / Exporter en PDF</Button>
      </div>
      <ConventionDocument c={data.convention} />
    </div>
  );
}

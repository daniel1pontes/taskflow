"use client";

import * as React from "react";
import { useRouter, useParams, useSearchParams } from "next/navigation";
import { CheckCircle2, XCircle } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Card, CardHeader, CardTitle, CardDescription, CardContent, CardFooter } from "@/components/ui/card";
import { apiRequest } from "@/lib/api";

export default function InviteAcceptPage() {
  const router = useRouter();
  const { token } = useParams();
  const searchParams = useSearchParams();
  const boardId = searchParams.get("boardId") || "";
  
  const [loading, setLoading] = React.useState(false);
  const [result, setResult] = React.useState<"success" | "error" | null>(null);
  const [message, setMessage] = React.useState("");

  const handleAction = async (action: "accept" | "decline") => {
    setLoading(true);
    try {
      await apiRequest(`/boards/${boardId}/invites/${action}`, {
        method: "POST",
        body: JSON.stringify({ token }),
      });
      setResult("success");
      setMessage(
        action === "accept"
          ? "Convite aceito com sucesso! Redirecionando..."
          : "Convite recusado com sucesso."
      );
      setTimeout(() => {
        router.push(action === "accept" ? `/board/${boardId}` : "/");
      }, 3000);
    } catch (err: any) {
      setResult("error");
      setMessage(err.message || "Ocorreu um erro ao processar o convite.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="flex min-h-screen items-center justify-center bg-gradient-to-br from-blue-50 to-slate-100 p-4 dark:from-slate-900 dark:to-slate-950">
      <Card className="w-full max-w-md shadow-2xl backdrop-blur-md bg-card/90 border border-border">
        <CardHeader className="text-center">
          <CardTitle className="text-2xl font-bold text-primary">
            Convite para Quadro Colaborativo
          </CardTitle>
          <CardDescription>
            Você foi convidado para participar de um quadro no TaskFlow.
          </CardDescription>
        </CardHeader>
        <CardContent className="space-y-4 text-center">
          {result === "success" && (
            <div className="flex flex-col items-center gap-2 p-4 bg-green-500/10 rounded-lg text-green-600 dark:text-green-400">
              <CheckCircle2 className="h-12 w-12 text-green-500" />
              <p className="text-sm font-medium">{message}</p>
            </div>
          )}

          {result === "error" && (
            <div className="flex flex-col items-center gap-2 p-4 bg-destructive/10 rounded-lg text-destructive dark:text-red-400">
              <XCircle className="h-12 w-12 text-red-500" />
              <p className="text-sm font-medium">{message}</p>
            </div>
          )}

          {!result && (
            <p className="text-sm text-muted-foreground">
              Deseja aceitar o convite e se tornar membro deste quadro?
            </p>
          )}
        </CardContent>
        {!result && (
          <CardFooter className="flex gap-4">
            <Button
              variant="outline"
              className="flex-1"
              disabled={loading}
              onClick={() => handleAction("decline")}
            >
              Recusar
            </Button>
            <Button
              className="flex-1"
              disabled={loading}
              onClick={() => handleAction("accept")}
            >
              Aceitar Convite
            </Button>
          </CardFooter>
        )}
      </Card>
    </div>
  );
}

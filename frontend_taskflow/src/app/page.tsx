"use client";

import * as React from "react";
import { useRouter } from "next/navigation";
import { Plus, LogOut, LayoutGrid, Calendar, User as UserIcon } from "lucide-react";
import { useAuth } from "@/hooks/useAuth";
import { Button } from "@/components/ui/button";
import { Card, CardHeader, CardTitle, CardDescription, CardContent } from "@/components/ui/card";
import { Dialog } from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Avatar } from "@/components/ui/avatar";
import { Board } from "@/types";
import { apiRequest } from "@/lib/api";

export default function DashboardPage() {
  const router = useRouter();
  const { user, loading, logout } = useAuth();
  const [boards, setBoards] = React.useState<Board[]>([]);
  const [isModalOpen, setIsModalOpen] = React.useState(false);
  const [newBoardName, setNewBoardName] = React.useState("");
  const [newBoardDesc, setNewBoardDesc] = React.useState("");
  const [actionLoading, setActionLoading] = React.useState(false);

  const fetchBoards = React.useCallback(async () => {
    try {
      const data = await apiRequest<Board[]>("/boards");
      setBoards(data);
    } catch (err) {
      console.error("Erro ao carregar os quadros", err);
    }
  }, []);

  React.useEffect(() => {
    if (!loading && !user) {
      router.push("/login");
    } else if (user) {
      fetchBoards();
    }
  }, [user, loading, router, fetchBoards]);

  const handleCreateBoard = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!newBoardName.trim()) return;
    setActionLoading(true);

    try {
      await apiRequest("/boards", {
        method: "POST",
        body: JSON.stringify({
          name: newBoardName,
          description: newBoardDesc,
        }),
      });
      setNewBoardName("");
      setNewBoardDesc("");
      setIsModalOpen(false);
      fetchBoards();
    } catch (err) {
      console.error("Erro ao criar quadro", err);
    } finally {
      setActionLoading(false);
    }
  };

  if (loading || !user) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-background">
        <p className="text-muted-foreground animate-pulse">Carregando...</p>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-background">
      {/* Header */}
      <header className="sticky top-0 z-40 w-full border-b border-border bg-card/85 backdrop-blur-md">
        <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-4 sm:px-6 lg:px-8">
          <div className="flex items-center gap-2">
            <LayoutGrid className="h-6 w-6 text-primary" />
            <span className="text-xl font-bold tracking-tight text-foreground">
              TaskFlow
            </span>
          </div>

          <div className="flex items-center gap-4">
            <div className="flex items-center gap-2">
              <Avatar name={user.name} />
              <div className="hidden text-left sm:block">
                <p className="text-sm font-medium text-foreground">{user.name}</p>
                <p className="text-xs text-muted-foreground">{user.email}</p>
              </div>
            </div>
            <Button
              variant="ghost"
              size="sm"
              onClick={logout}
              className="h-9 w-9 p-0 rounded-lg text-muted-foreground hover:text-destructive"
              aria-label="Sair"
            >
              <LogOut className="h-5 w-5" />
            </Button>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
        <div className="flex items-center justify-between mb-8">
          <div>
            <h1 className="text-3xl font-bold tracking-tight text-foreground">
              Seus Quadros
            </h1>
            <p className="text-muted-foreground mt-1">
              Visualize ou crie quadros colaborativos de tarefas
            </p>
          </div>
          <Button onClick={() => setIsModalOpen(true)} className="gap-2">
            <Plus className="h-4 w-4" /> Novo Quadro
          </Button>
        </div>

        {/* Board Grid */}
        <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
          {boards.map((board) => (
            <Card
              key={board.id}
              onClick={() => router.push(`/board/${board.id}`)}
              className="group relative flex flex-col justify-between overflow-hidden cursor-pointer hover:shadow-md transition-shadow duration-200"
            >
              <CardHeader>
                <CardTitle className="group-hover:text-primary transition-colors duration-200">
                  {board.name}
                </CardTitle>
                <CardDescription className="line-clamp-2">
                  {board.description || "Sem descrição"}
                </CardDescription>
              </CardHeader>
              <CardContent className="flex items-center gap-4 text-xs text-muted-foreground pt-4 border-t border-border/50">
                <span className="flex items-center gap-1">
                  <UserIcon className="h-3 w-3" /> {board.owner.name}
                </span>
                <span className="flex items-center gap-1">
                  <Calendar className="h-3 w-3" />{" "}
                  {new Date(board.createdAt).toLocaleDateString("pt-BR")}
                </span>
              </CardContent>
            </Card>
          ))}

          {boards.length === 0 && (
            <div className="col-span-full py-16 text-center border border-dashed border-border rounded-xl">
              <LayoutGrid className="mx-auto h-12 w-12 text-muted-foreground/50 mb-3" />
              <h3 className="text-lg font-medium text-foreground">
                Nenhum quadro encontrado
              </h3>
              <p className="text-muted-foreground text-sm mt-1">
                Crie um novo quadro colaborativo para começar a organizar suas tarefas.
              </p>
              <Button
                variant="outline"
                onClick={() => setIsModalOpen(true)}
                className="mt-4 gap-2"
              >
                <Plus className="h-4 w-4" /> Criar Primeiro Quadro
              </Button>
            </div>
          )}
        </div>
      </main>

      {/* Creation Modal */}
      <Dialog
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        title="Criar Novo Quadro"
      >
        <form onSubmit={handleCreateBoard} className="space-y-4">
          <Input
            label="Nome do Quadro"
            id="boardName"
            type="text"
            placeholder="Ex: Desenvolvimento App"
            value={newBoardName}
            onChange={(e) => setNewBoardName(e.target.value)}
            required
          />
          <Input
            label="Descrição (opcional)"
            id="boardDesc"
            type="text"
            placeholder="Breve resumo sobre o objetivo do quadro"
            value={newBoardDesc}
            onChange={(e) => setNewBoardDesc(e.target.value)}
          />
          <div className="flex justify-end gap-3 pt-2">
            <Button
              type="button"
              variant="outline"
              onClick={() => setIsModalOpen(false)}
            >
              Cancelar
            </Button>
            <Button type="submit" disabled={actionLoading}>
              {actionLoading ? "Criando..." : "Criar Quadro"}
            </Button>
          </div>
        </form>
      </Dialog>
    </div>
  );
}

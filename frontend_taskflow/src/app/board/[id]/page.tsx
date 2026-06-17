"use client";

import * as React from "react";
import { useRouter, useParams } from "next/navigation";
import { ArrowLeft, Plus, UserPlus, Users, MessageSquare, CheckCircle, Clock, AlertCircle } from "lucide-react";
import { useAuth } from "@/hooks/useAuth";
import { Button } from "@/components/ui/button";
import { Card, CardHeader, CardTitle, CardContent } from "@/components/ui/card";
import { Dialog } from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Avatar } from "@/components/ui/avatar";
import { Board, Task, User, BoardMember, Priority, TaskStatus } from "@/types";
import { apiRequest } from "@/lib/api";

export default function BoardPage() {
  const router = useRouter();
  const { id: boardId } = useParams();
  const { user, loading } = useAuth();
  
  const [board, setBoard] = React.useState<Board | null>(null);
  const [tasks, setTasks] = React.useState<Task[]>([]);
  const [members, setMembers] = React.useState<BoardMember[]>([]);
  
  // Modals state
  const [isInviteModalOpen, setIsInviteModalOpen] = React.useState(false);
  const [isTaskModalOpen, setIsTaskModalOpen] = React.useState(false);
  
  // Invite form state
  const [inviteEmail, setInviteEmail] = React.useState("");
  
  // Task form state
  const [taskTitle, setTaskTitle] = React.useState("");
  const [taskDesc, setTaskDesc] = React.useState("");
  const [taskPriority, setTaskPriority] = React.useState<Priority>("MEDIUM");
  
  const [actionLoading, setActionLoading] = React.useState(false);

  const fetchBoardDetails = React.useCallback(async () => {
    try {
      const boardData = await apiRequest<Board>(`/boards/${boardId}`);
      setBoard(boardData);

      const tasksData = await apiRequest<Task[]>(`/boards/${boardId}/tasks`);
      setTasks(tasksData);

      const membersData = await apiRequest<BoardMember[]>(`/boards/${boardId}/members`);
      setMembers(membersData);
    } catch (err) {
      console.error("Erro ao obter dados do quadro", err);
      router.push("/");
    }
  }, [boardId, router]);

  React.useEffect(() => {
    if (!loading && !user) {
      router.push("/login");
    } else if (user) {
      fetchBoardDetails();
    }
  }, [user, loading, fetchBoardDetails, router]);

  const handleSendInvite = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!inviteEmail.trim()) return;
    setActionLoading(true);

    try {
      await apiRequest(`/boards/${boardId}/invites`, {
        method: "POST",
        body: JSON.stringify({ email: inviteEmail }),
      });
      setInviteEmail("");
      setIsInviteModalOpen(false);
      alert("Convite enviado com sucesso!");
    } catch (err: any) {
      alert(err.message || "Erro ao enviar convite");
    } finally {
      setActionLoading(false);
    }
  };

  const handleCreateTask = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!taskTitle.trim()) return;
    setActionLoading(true);

    try {
      await apiRequest(`/boards/${boardId}/tasks`, {
        method: "POST",
        body: JSON.stringify({
          title: taskTitle,
          description: taskDesc,
          priority: taskPriority,
        }),
      });
      setTaskTitle("");
      setTaskDesc("");
      setTaskPriority("MEDIUM");
      setIsTaskModalOpen(false);
      fetchBoardDetails();
    } catch (err: any) {
      alert(err.message || "Erro ao criar tarefa");
    } finally {
      setActionLoading(false);
    }
  };

  const handleUpdateTaskStatus = async (taskId: string, currentStatus: TaskStatus) => {
    const nextStatusMap: Record<TaskStatus, TaskStatus> = {
      PENDING: "IN_PROGRESS",
      IN_PROGRESS: "DONE",
      DONE: "PENDING",
    };
    const nextStatus = nextStatusMap[currentStatus];
    
    try {
      await apiRequest(`/boards/${boardId}/tasks/${taskId}/status`, {
        method: "PATCH",
        body: JSON.stringify({ status: nextStatus }),
      });
      fetchBoardDetails();
    } catch (err: any) {
      alert(err.message || "Erro ao atualizar status");
    }
  };

  if (loading || !board) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-background">
        <p className="text-muted-foreground animate-pulse">Carregando quadro...</p>
      </div>
    );
  }

  const columns: { title: string; status: TaskStatus; icon: React.ReactNode }[] = [
    { title: "Pendente", status: "PENDING", icon: <AlertCircle className="h-5 w-5 text-amber-500" /> },
    { title: "Em Andamento", status: "IN_PROGRESS", icon: <Clock className="h-5 w-5 text-blue-500" /> },
    { title: "Concluído", status: "DONE", icon: <CheckCircle className="h-5 w-5 text-green-500" /> },
  ];

  return (
    <div className="min-h-screen bg-slate-50 dark:bg-slate-950">
      {/* Top Bar */}
      <header className="sticky top-0 z-45 border-b border-border bg-card/85 backdrop-blur-md">
        <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-4 sm:px-6 lg:px-8">
          <div className="flex items-center gap-3">
            <Button
              variant="ghost"
              size="sm"
              onClick={() => router.push("/")}
              className="h-9 w-9 p-0 rounded-lg text-muted-foreground"
            >
              <ArrowLeft className="h-5 w-5" />
            </Button>
            <div>
              <h1 className="text-lg font-bold text-foreground">{board.name}</h1>
              <p className="text-xs text-muted-foreground hidden sm:block">
                {board.description || "Sem descrição"}
              </p>
            </div>
          </div>

          <div className="flex items-center gap-2">
            <div className="flex -space-x-2 mr-2">
              {members.slice(0, 3).map((member) => (
                <Avatar
                  key={member.id}
                  name={member.user.name}
                  className="border-2 border-card h-8 w-8"
                />
              ))}
              {members.length > 3 && (
                <div className="flex h-8 w-8 items-center justify-center rounded-full border-2 border-card bg-secondary text-[10px] font-bold text-secondary-foreground">
                  +{members.length - 3}
                </div>
              )}
            </div>

            <Button
              variant="outline"
              size="sm"
              onClick={() => setIsInviteModalOpen(true)}
              className="gap-2 h-9"
            >
              <UserPlus className="h-4 w-4" /> Convidar
            </Button>

            <Button size="sm" onClick={() => setIsTaskModalOpen(true)} className="gap-2 h-9">
              <Plus className="h-4 w-4" /> Nova Tarefa
            </Button>
          </div>
        </div>
      </header>

      {/* Columns Grid */}
      <main className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
        <div className="grid gap-6 md:grid-cols-3">
          {columns.map((col) => {
            const colTasks = tasks.filter((t) => t.status === col.status);
            return (
              <div
                key={col.status}
                className="flex flex-col max-h-[80vh] rounded-xl bg-slate-100 dark:bg-slate-900 border border-border/50 p-4"
              >
                <div className="flex items-center justify-between mb-4">
                  <div className="flex items-center gap-2">
                    {col.icon}
                    <h2 className="font-semibold text-foreground">{col.title}</h2>
                  </div>
                  <span className="text-xs font-semibold bg-white dark:bg-slate-800 border border-border px-2 py-0.5 rounded-full text-muted-foreground">
                    {colTasks.length}
                  </span>
                </div>

                <div className="flex-1 overflow-y-auto space-y-3 pr-1">
                  {colTasks.map((task) => (
                    <Card
                      key={task.id}
                      onClick={() => router.push(`/board/${boardId}/task/${task.id}`)}
                      className="group cursor-pointer hover:border-primary/50 transition-colors duration-200"
                    >
                      <CardContent className="p-4">
                        <div className="flex items-start justify-between gap-2">
                          <h3 className="font-medium text-sm text-foreground line-clamp-2 group-hover:text-primary transition-colors duration-200">
                            {task.title}
                          </h3>
                        </div>
                        {task.description && (
                          <p className="text-xs text-muted-foreground mt-1 line-clamp-2">
                            {task.description}
                          </p>
                        )}
                        <div className="flex items-center justify-between mt-4 pt-3 border-t border-border/50">
                          <span
                            className={`text-[10px] font-semibold uppercase px-2 py-0.5 rounded ${
                              task.priority === "HIGH"
                                ? "bg-red-500/10 text-red-600"
                                : task.priority === "MEDIUM"
                                ? "bg-blue-500/10 text-blue-600"
                                : "bg-slate-500/10 text-slate-600"
                            }`}
                          >
                            {task.priority}
                          </span>
                          
                          <div className="flex items-center gap-2">
                            <Button
                              variant="ghost"
                              size="sm"
                              onClick={(e) => {
                                e.stopPropagation();
                                handleUpdateTaskStatus(task.id, task.status);
                              }}
                              className="h-6 px-1.5 text-[10px] text-muted-foreground hover:text-primary"
                            >
                              Mover
                            </Button>
                            {task.assignee && (
                              <Avatar
                                name={task.assignee.name}
                                className="h-6 w-6"
                              />
                            )}
                          </div>
                        </div>
                      </CardContent>
                    </Card>
                  ))}

                  {colTasks.length === 0 && (
                    <div className="flex flex-col items-center justify-center py-12 text-center text-muted-foreground/60">
                      <p className="text-xs">Nenhuma tarefa aqui</p>
                    </div>
                  )}
                </div>
              </div>
            );
          })}
        </div>
      </main>

      {/* Invite Member Modal */}
      <Dialog
        isOpen={isInviteModalOpen}
        onClose={() => setIsInviteModalOpen(false)}
        title="Convidar Membro"
      >
        <form onSubmit={handleSendInvite} className="space-y-4">
          <Input
            label="Endereço de E-mail"
            id="inviteEmail"
            type="email"
            placeholder="email@exemplo.com"
            value={inviteEmail}
            onChange={(e) => setInviteEmail(e.target.value)}
            required
          />
          <div className="flex justify-end gap-3 pt-2">
            <Button
              type="button"
              variant="outline"
              onClick={() => setIsInviteModalOpen(false)}
            >
              Cancelar
            </Button>
            <Button type="submit" disabled={actionLoading}>
              {actionLoading ? "Enviando..." : "Enviar Convite"}
            </Button>
          </div>
        </form>
      </Dialog>

      {/* Create Task Modal */}
      <Dialog
        isOpen={isTaskModalOpen}
        onClose={() => setIsTaskModalOpen(false)}
        title="Criar Nova Tarefa"
      >
        <form onSubmit={handleCreateTask} className="space-y-4">
          <Input
            label="Título da Tarefa"
            id="taskTitle"
            type="text"
            placeholder="Ex: Refatorar API"
            value={taskTitle}
            onChange={(e) => setTaskTitle(e.target.value)}
            required
          />
          <Input
            label="Descrição (opcional)"
            id="taskDesc"
            type="text"
            placeholder="Ex: Melhorar performance do banco de dados"
            value={taskDesc}
            onChange={(e) => setTaskDesc(e.target.value)}
          />
          <div className="space-y-1.5">
            <label className="text-sm font-medium text-foreground">
              Prioridade
            </label>
            <select
              value={taskPriority}
              onChange={(e) => setTaskPriority(e.target.value as Priority)}
              className="flex h-10 w-full rounded-lg border border-input bg-card px-3 py-2 text-sm text-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2"
            >
              <option value="LOW">Baixa</option>
              <option value="MEDIUM">Média</option>
              <option value="HIGH">Alta</option>
            </select>
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <Button
              type="button"
              variant="outline"
              onClick={() => setIsTaskModalOpen(false)}
            >
              Cancelar
            </Button>
            <Button type="submit" disabled={actionLoading}>
              {actionLoading ? "Criando..." : "Criar Tarefa"}
            </Button>
          </div>
        </form>
      </Dialog>
    </div>
  );
}

"use client";

import * as React from "react";
import { useRouter, useParams } from "next/navigation";
import { ArrowLeft, Trash2, Send, Edit, Save, X } from "lucide-react";
import { useAuth } from "@/hooks/useAuth";
import { Button } from "@/components/ui/button";
import { Card, CardHeader, CardTitle, CardContent } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Avatar } from "@/components/ui/avatar";
import { Task, Comment, Priority, TaskStatus } from "@/types";
import { apiRequest } from "@/lib/api";

export default function TaskDetailPage() {
  const router = useRouter();
  const { id: boardId, taskId } = useParams();
  const { user, loading } = useAuth();
  
  const [task, setTask] = React.useState<Task | null>(null);
  const [comments, setComments] = React.useState<Comment[]>([]);
  const [newComment, setNewComment] = React.useState("");
  const [editingCommentId, setEditingCommentId] = React.useState<string | null>(null);
  const [editingCommentText, setEditingCommentText] = React.useState("");
  const [actionLoading, setActionLoading] = React.useState(false);

  const fetchTaskDetails = React.useCallback(async () => {
    try {
      const taskData = await apiRequest<Task>(`/boards/${boardId}/tasks/${taskId}`);
      setTask(taskData);

      const commentsData = await apiRequest<Comment[]>(`/boards/${boardId}/tasks/${taskId}/comments`);
      setComments(commentsData);
    } catch (err) {
      console.error("Erro ao obter dados da tarefa", err);
      router.push(`/board/${boardId}`);
    }
  }, [boardId, taskId, router]);

  React.useEffect(() => {
    if (!loading && !user) {
      router.push("/login");
    } else if (user) {
      fetchTaskDetails();
    }
  }, [user, loading, fetchTaskDetails, router]);

  const handleCreateComment = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!newComment.trim()) return;
    setActionLoading(true);

    try {
      await apiRequest(`/boards/${boardId}/tasks/${taskId}/comments`, {
        method: "POST",
        body: JSON.stringify({ content: newComment }),
      });
      setNewComment("");
      fetchTaskDetails();
    } catch (err: any) {
      alert(err.message || "Erro ao adicionar comentário");
    } finally {
      setActionLoading(false);
    }
  };

  const handleUpdateStatus = async (status: TaskStatus) => {
    try {
      await apiRequest(`/boards/${boardId}/tasks/${taskId}/status`, {
        method: "PATCH",
        body: JSON.stringify({ status }),
      });
      fetchTaskDetails();
    } catch (err: any) {
      alert(err.message || "Erro ao atualizar status");
    }
  };

  const handleDeleteTask = async () => {
    if (!confirm("Tem certeza que deseja excluir esta tarefa?")) return;
    try {
      await apiRequest(`/boards/${boardId}/tasks/${taskId}`, {
        method: "DELETE",
      });
      router.push(`/board/${boardId}`);
    } catch (err: any) {
      alert(err.message || "Erro ao excluir tarefa");
    }
  };

  const handleEditComment = async (commentId: string) => {
    if (!editingCommentText.trim()) return;
    try {
      await apiRequest(`/boards/${boardId}/tasks/${taskId}/comments/${commentId}`, {
        method: "PUT",
        body: JSON.stringify({ content: editingCommentText }),
      });
      setEditingCommentId(null);
      setEditingCommentText("");
      fetchTaskDetails();
    } catch (err: any) {
      alert(err.message || "Erro ao editar comentário");
    }
  };

  const handleDeleteComment = async (commentId: string) => {
    if (!confirm("Deseja excluir este comentário?")) return;
    try {
      await apiRequest(`/boards/${boardId}/tasks/${taskId}/comments/${commentId}`, {
        method: "DELETE",
      });
      fetchTaskDetails();
    } catch (err: any) {
      alert(err.message || "Erro ao excluir comentário");
    }
  };

  if (loading || !task) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-background">
        <p className="text-muted-foreground animate-pulse">Carregando tarefa...</p>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-slate-50 dark:bg-slate-950">
      {/* Header */}
      <header className="sticky top-0 z-40 border-b border-border bg-card/85 backdrop-blur-md">
        <div className="mx-auto flex h-16 max-w-4xl items-center justify-between px-4">
          <div className="flex items-center gap-3">
            <Button
              variant="ghost"
              size="sm"
              onClick={() => router.push(`/board/${boardId}`)}
              className="h-9 w-9 p-0 rounded-lg text-muted-foreground"
            >
              <ArrowLeft className="h-5 w-5" />
            </Button>
            <h1 className="text-lg font-bold text-foreground">Detalhe da Tarefa</h1>
          </div>

          <Button
            variant="destructive"
            size="sm"
            onClick={handleDeleteTask}
            className="gap-2 h-9"
          >
            <Trash2 className="h-4 w-4" /> Excluir Tarefa
          </Button>
        </div>
      </header>

      {/* Main Container */}
      <main className="mx-auto max-w-4xl px-4 py-8 space-y-6">
        <Card>
          <CardHeader>
            <div className="flex flex-wrap items-center gap-2 mb-2">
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
              <span className="text-[10px] font-semibold uppercase px-2 py-0.5 rounded bg-slate-200 dark:bg-slate-800 text-slate-700 dark:text-slate-300">
                {task.status}
              </span>
            </div>
            <CardTitle className="text-2xl font-bold">{task.title}</CardTitle>
          </CardHeader>
          <CardContent className="space-y-6">
            <div>
              <h3 className="text-sm font-semibold text-foreground mb-1">
                Descrição
              </h3>
              <p className="text-sm text-muted-foreground">
                {task.description || "Nenhuma descrição fornecida para esta tarefa."}
              </p>
            </div>

            {/* Properties Grid */}
            <div className="grid grid-cols-2 gap-4 pt-4 border-t border-border/50">
              <div>
                <h4 className="text-xs font-semibold text-muted-foreground uppercase">
                  Responsável
                </h4>
                <div className="flex items-center gap-2 mt-1">
                  {task.assignee ? (
                    <>
                      <Avatar name={task.assignee.name} className="h-7 w-7" />
                      <span className="text-sm text-foreground">
                        {task.assignee.name}
                      </span>
                    </>
                  ) : (
                    <span className="text-sm text-muted-foreground">Ninguém atribuído</span>
                  )}
                </div>
              </div>

              <div>
                <h4 className="text-xs font-semibold text-muted-foreground uppercase mb-1">
                  Mudar Status
                </h4>
                <select
                  value={task.status}
                  onChange={(e) => handleUpdateStatus(e.target.value as TaskStatus)}
                  className="h-8 rounded-lg border border-input bg-card px-2 text-xs text-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring"
                >
                  <option value="PENDING">Pendente</option>
                  <option value="IN_PROGRESS">Em Andamento</option>
                  <option value="DONE">Concluído</option>
                </select>
              </div>
            </div>
          </CardContent>
        </Card>

        {/* Comments Section */}
        <div className="space-y-4">
          <h2 className="text-xl font-bold text-foreground">Comentários</h2>

          {/* Comment Form */}
          <form onSubmit={handleCreateComment} className="flex gap-2">
            <Input
              id="newComment"
              type="text"
              placeholder="Adicione um comentário..."
              value={newComment}
              onChange={(e) => setNewComment(e.target.value)}
              required
            />
            <Button type="submit" className="h-10" disabled={actionLoading}>
              <Send className="h-4 w-4" />
            </Button>
          </form>

          {/* Comments List */}
          <div className="space-y-4 pt-2">
            {comments.map((comment) => (
              <div key={comment.id} className="flex gap-3 items-start">
                <Avatar name={comment.author.name} className="h-8 w-8 mt-0.5" />
                <div className="flex-1 rounded-xl bg-card border border-border p-3.5 shadow-sm">
                  <div className="flex items-center justify-between gap-2 mb-1">
                    <span className="text-xs font-bold text-foreground">
                      {comment.author.name}
                    </span>
                    <span className="text-[10px] text-muted-foreground">
                      {new Date(comment.createdAt).toLocaleString("pt-BR")}
                    </span>
                  </div>

                  {editingCommentId === comment.id ? (
                    <div className="flex items-center gap-2 mt-2">
                      <Input
                        id="editingComment"
                        type="text"
                        value={editingCommentText}
                        onChange={(e) => setEditingCommentText(e.target.value)}
                        required
                      />
                      <Button
                        variant="ghost"
                        size="sm"
                        onClick={() => handleEditComment(comment.id)}
                        className="h-9 w-9 p-0 text-green-600"
                      >
                        <Save className="h-4 w-4" />
                      </Button>
                      <Button
                        variant="ghost"
                        size="sm"
                        onClick={() => setEditingCommentId(null)}
                        className="h-9 w-9 p-0 text-muted-foreground"
                      >
                        <X className="h-4 w-4" />
                      </Button>
                    </div>
                  ) : (
                    <p className="text-sm text-foreground">{comment.content}</p>
                  )}

                  {/* Comment actions */}
                  {user?.id === comment.author.id && editingCommentId !== comment.id && (
                    <div className="flex items-center gap-2 justify-end mt-2 pt-2 border-t border-border/30">
                      <Button
                        variant="ghost"
                        size="sm"
                        onClick={() => {
                          setEditingCommentId(comment.id);
                          setEditingCommentText(comment.content);
                        }}
                        className="h-6 px-2 text-[10px] text-muted-foreground hover:text-primary"
                      >
                        <Edit className="h-3 w-3 mr-1" /> Editar
                      </Button>
                      <Button
                        variant="ghost"
                        size="sm"
                        onClick={() => handleDeleteComment(comment.id)}
                        className="h-6 px-2 text-[10px] text-destructive hover:bg-destructive/10"
                      >
                        <Trash2 className="h-3 w-3 mr-1" /> Excluir
                      </Button>
                    </div>
                  )}
                </div>
              </div>
            ))}

            {comments.length === 0 && (
              <p className="text-sm text-muted-foreground text-center py-6">
                Nenhum comentário adicionado ainda.
              </p>
            )}
          </div>
        </div>
      </main>
    </div>
  );
}

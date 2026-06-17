export type BoardRole = 'OWNER' | 'ADMIN' | 'MEMBER';
export type InviteStatus = 'PENDING' | 'ACCEPTED' | 'DECLINED' | 'EXPIRED';
export type TaskStatus = 'PENDING' | 'IN_PROGRESS' | 'DONE';
export type Priority = 'LOW' | 'MEDIUM' | 'HIGH';

export interface User {
  id: string;
  name: string;
  email: string;
  createdAt: string;
}

export interface Board {
  id: string;
  name: string;
  description?: string;
  owner: User;
  createdAt: string;
}

export interface BoardMember {
  id: string;
  board: Board;
  user: User;
  role: BoardRole;
  joinedAt: string;
}

export interface BoardInvite {
  id: string;
  board: Board;
  invitedBy: User;
  email: string;
  token: string;
  status: InviteStatus;
  expiresAt: string;
  createdAt: string;
}

export interface Task {
  id: string;
  title: string;
  description?: string;
  status: TaskStatus;
  priority: Priority;
  dueDate?: string;
  board: Board;
  createdBy: User;
  assignee?: User;
  createdAt: string;
  updatedAt: string;
}

export interface Comment {
  id: string;
  content: string;
  task: Task;
  author: User;
  createdAt: string;
  updatedAt: string;
}

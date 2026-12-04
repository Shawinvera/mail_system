export type MailCategory =
  | 'Primary'
  | 'Job applications'
  | 'Social'
  | 'Promotions'
  | 'Transactions'
  | 'Updates'
  | 'Spam & suspicious';

export type MailPriority = 'High' | 'Medium' | 'Low';

export interface MailMessage {
  id: number;
  sender: string;
  initials: string;
  email: string;
  avatarClass: string;
  category: MailCategory;
  subject: string;
  excerpt: string;
  receivedAt: string;
  unread: boolean;
  starred: boolean;
  priority: MailPriority;
  summary: string;
  action: string;
  body: string;
  company?: string;
  position?: string;
}

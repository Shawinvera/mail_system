import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Injectable, signal } from '@angular/core';
import { Observable } from 'rxjs';
import { MailCategory, MailMessage, MailPriority } from './email.model';

interface EmailApiResponse {
  id: number;
  sender: string;
  senderEmail: string;
  subject: string;
  excerpt: string;
  body: string;
  category: string;
  priority: 'HIGH' | 'MEDIUM' | 'LOW';
  unread: boolean;
  starred: boolean;
  receivedAt: string;
  summary: string;
  suggestedAction: string;
  company?: string;
  position?: string;
}

export interface OverviewApiResponse {
  totalEmails: number;
  unreadEmails: number;
  actionRequiredEmails: number;
  activeJobApplications: number;
  upcomingInterviews: number;
}

export interface JobApplicationApiResponse {
  id: number;
  company: string;
  position: string;
  status: string;
  appliedAt: string;
  nextEventAt?: string;
  assessmentDeadline?: string;
  recruiterName?: string;
  recruiterEmail?: string;
  jobDescriptionUrl?: string;
}

export interface CvProfileResponse {
  id: number;
  fileName: string;
  uploadedAt: string;
  textLength: number;
}

export interface CoverLetterResponse {
  id: number;
  company: string;
  position: string;
  content: string;
  generatedAt: string;
}

export interface MailAccountResponse {
  id: number;
  emailAddress: string;
  imapHost: string;
  imapPort: number;
  connectedAt: string;
  active: boolean;
}

@Injectable({ providedIn: 'root' })
export class EmailService {
  private readonly apiUrl = 'http://localhost:8080/api';
  readonly messages = signal<MailMessage[]>([]);
  readonly overview = signal<OverviewApiResponse | null>(null);
  readonly jobApplications = signal<JobApplicationApiResponse[]>([]);
  readonly loading = signal(false);
  readonly error = signal('');

  constructor(private readonly http: HttpClient) {
    this.loadOverview();
    this.loadJobApplications();
  }

  // ── Career Assistant ──────────────────────────────────────────────────────

  private sessionId(): string {
    let id = localStorage.getItem('mailflow_session_id');
    if (!id) {
      id = crypto.randomUUID();
      localStorage.setItem('mailflow_session_id', id);
    }
    return id;
  }

  private sessionHeaders(): HttpHeaders {
    return new HttpHeaders({ 'X-Session-Id': this.sessionId() });
  }

  uploadCv(file: File): Observable<CvProfileResponse> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<CvProfileResponse>(`${this.apiUrl}/career-assistant/cv`, formData, {
      headers: this.sessionHeaders(),
    });
  }

  getCvProfile(): Observable<CvProfileResponse | null> {
    return this.http.get<CvProfileResponse | null>(`${this.apiUrl}/career-assistant/cv`, {
      headers: this.sessionHeaders(),
    });
  }

  generateCoverLetter(company: string, position: string, jobDescription: string): Observable<CoverLetterResponse> {
    return this.http.post<CoverLetterResponse>(
      `${this.apiUrl}/career-assistant/cover-letters`,
      { company, position, jobDescription },
      { headers: this.sessionHeaders() },
    );
  }

  listCoverLetters(): Observable<CoverLetterResponse[]> {
    return this.http.get<CoverLetterResponse[]>(`${this.apiUrl}/career-assistant/cover-letters`, {
      headers: this.sessionHeaders(),
    });
  }

  updateCoverLetter(id: number, content: string): Observable<CoverLetterResponse> {
    return this.http.put<CoverLetterResponse>(
      `${this.apiUrl}/career-assistant/cover-letters/${id}`,
      { content },
      { headers: this.sessionHeaders() },
    );
  }

  deleteCoverLetter(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/career-assistant/cover-letters/${id}`, {
      headers: this.sessionHeaders(),
    });
  }

  exportCoverLetterDocx(id: number): Observable<Blob> {
    return this.http.get(`${this.apiUrl}/career-assistant/cover-letters/${id}/export/docx`, {
      headers: this.sessionHeaders(),
      responseType: 'blob',
    });
  }

  // ── Mail Account (IMAP) ───────────────────────────────────────────────────

  connectMailAccount(emailAddress: string, imapHost: string, imapPort: number, appPassword: string): Observable<MailAccountResponse> {
    return this.http.post<MailAccountResponse>(`${this.apiUrl}/mail-accounts`,
      { emailAddress, imapHost, imapPort, appPassword },
      { headers: this.sessionHeaders() });
  }

  listMailAccounts(): Observable<MailAccountResponse[]> {
    return this.http.get<MailAccountResponse[]>(`${this.apiUrl}/mail-accounts`,
      { headers: this.sessionHeaders() });
  }

  syncMailAccount(id: number): Observable<{ newEmails: number }> {
    return this.http.post<{ newEmails: number }>(`${this.apiUrl}/mail-accounts/${id}/sync`, {},
      { headers: this.sessionHeaders() });
  }

  disconnectMailAccount(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/mail-accounts/${id}`,
      { headers: this.sessionHeaders() });
  }

  // ── Email ─────────────────────────────────────────────────────────────────

  loadEmails(    options: {
      category?: string;
      unread?: boolean;
      starred?: boolean;
      search?: string;
    } = {},
  ): void {
    this.loading.set(true);
    this.error.set('');
    let params = new HttpParams();

    if (options.category) {
      params = params.set('category', this.categoryEnum(options.category));
    }
    if (options.unread !== undefined) params = params.set('unread', String(options.unread));
    if (options.starred !== undefined) params = params.set('starred', String(options.starred));
    if (options.search?.trim()) params = params.set('search', options.search.trim());

    this.http.get<EmailApiResponse[]>(`${this.apiUrl}/emails`, { params }).subscribe({
      next: (emails) => {
        this.messages.set(emails.map((email) => this.mapEmail(email)));
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.error.set('Could not reach the MailFlow backend.');
      },
    });
  }

  loadOverview(): void {
    this.http.get<OverviewApiResponse>(`${this.apiUrl}/overview`).subscribe({
      next: (overview) => this.overview.set(overview),
    });
  }

  loadJobApplications(): void {
    this.http.get<JobApplicationApiResponse[]>(`${this.apiUrl}/job-applications`).subscribe({
      next: (applications) => this.jobApplications.set(applications),
    });
  }

  markAsRead(id: number): void {
    this.http.patch<EmailApiResponse>(`${this.apiUrl}/emails/${id}/read`, {}).subscribe({
      next: (email) => this.replaceEmail(this.mapEmail(email)),
    });
  }

  toggleStar(id: number): void {
    const email = this.messages().find((message) => message.id === id);
    if (!email) return;
    const starred = !email.starred;
    this.http.patch<EmailApiResponse>(`${this.apiUrl}/emails/${id}/star`, { starred }).subscribe({
      next: (updated) => this.replaceEmail(this.mapEmail(updated)),
    });
  }

  private replaceEmail(updated: MailMessage): void {
    this.messages.update((messages) =>
      messages.map((message) => (message.id === updated.id ? updated : message)),
    );
  }

  private mapEmail(email: EmailApiResponse): MailMessage {
    const date = new Date(email.receivedAt);
    const isToday = date.toDateString() === new Date().toDateString();
    const receivedAt = isToday
      ? date.toLocaleTimeString([], { hour: 'numeric', minute: '2-digit' })
      : date.toLocaleDateString([], { month: 'short', day: 'numeric' });

    return {
      id: email.id,
      sender: email.sender,
      initials: this.initials(email.sender),
      email: email.senderEmail,
      avatarClass: this.avatarClass(email.sender, email.category),
      category: email.category as MailCategory,
      subject: email.subject,
      excerpt: email.excerpt,
      receivedAt,
      unread: email.unread,
      starred: email.starred,
      priority: (email.priority.toLowerCase()[0].toUpperCase() +
        email.priority.toLowerCase().slice(1)) as MailPriority,
      summary: email.summary,
      action: email.suggestedAction,
      body: email.body,
      company: email.company,
      position: email.position,
    };
  }

  private initials(sender: string): string {
    return sender
      .split(/\s+/)
      .map((part) => part[0])
      .join('')
      .slice(0, 2)
      .toUpperCase();
  }

  private avatarClass(sender: string, category: string): string {
    const name = sender.toLowerCase();
    if (name.includes('maya') || name.includes('northstar')) return 'avatar-northstar';
    if (name.includes('bright')) return 'avatar-brightside';
    if (name.includes('linkedin')) return 'avatar-linkedin';
    if (name.includes('alex')) return 'avatar-alex';
    if (name.includes('stripe')) return 'avatar-stripe';
    if (name.includes('notion')) return 'avatar-notion';
    if (name.includes('field')) return 'avatar-promo';
    if (name.includes('google')) return 'avatar-security';
    return category === 'Updates' ? 'avatar-notion' : 'avatar-northstar';
  }

  private categoryEnum(category: string): string {
    const categories: Record<string, string> = {
      Primary: 'PRIMARY',
      'Job applications': 'JOB_APPLICATIONS',
      Social: 'SOCIAL',
      Promotions: 'PROMOTIONS',
      Transactions: 'TRANSACTIONS',
      Updates: 'UPDATES',
      'Spam & suspicious': 'SPAM_SUSPICIOUS',
    };
    return categories[category] ?? category.toUpperCase().replaceAll(' ', '_');
  }
}

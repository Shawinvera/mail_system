import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { CareerAssistantComponent } from './career-assistant.component';
import { MailSettingsComponent } from './mail-settings.component';
import { EmailService } from './email.service';
import { MailCategory, MailMessage } from './email.model';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-root',
  templateUrl: './app.html',
  imports: [CareerAssistantComponent, MailSettingsComponent],
})
export class App {
  private readonly emailService = inject(EmailService);
  readonly emails = this.emailService.messages;
  readonly overview = this.emailService.overview;
  readonly jobApplications = this.emailService.jobApplications;
  readonly loading = this.emailService.loading;
  readonly backendError = this.emailService.error;
  readonly activeView = signal('Overview');
  readonly showCareerAssistant = signal(false);
  readonly showMailSettings = signal(false);
  readonly sidebarOpen = signal(false);

  toggleSidebar(): void { this.sidebarOpen.update(v => !v); }
  closeSidebar(): void  { this.sidebarOpen.set(false); }
  readonly activeTab = signal('All mail');
  readonly searchQuery = signal('');
  readonly unreadOnly = signal(false);
  readonly selectedEmail = signal<MailMessage | null>(null);
  readonly composeOpen = signal(false);
  readonly composeTo = signal('');
  readonly composeSubject = signal('');
  readonly composeBody = signal('');
  readonly customCategories = signal<string[]>([]);
  readonly toastMessage = signal('');
  readonly accountMenuOpen = signal(false);
  readonly accounts = signal([
    { name: 'Jordan Davis', email: 'jordan@email.com', initials: 'JD', active: true },
  ]);

  readonly categories: { name: MailCategory; dot: string; count?: number }[] = [
    { name: 'Primary', dot: 'primary', count: 3 },
    { name: 'Job applications', dot: 'jobs', count: 4 },
    { name: 'Social', dot: 'social', count: 5 },
    { name: 'Promotions', dot: 'promotions', count: 8 },
    { name: 'Transactions', dot: 'transactions' },
    { name: 'Updates', dot: 'updates' },
    { name: 'Spam & suspicious', dot: 'spam' },
  ];

  readonly visibleEmails = computed(() => {
    let result = this.emails();
    const view = this.activeView();

    if (view === 'Action required') {
      result = result.filter((email) => email.priority !== 'Low');
    } else if (view === 'Starred') {
      result = result.filter((email) => email.starred);
    } else if (view === 'Sent' || view === 'Drafts' || view === 'Snoozed' || view === 'Archive') {
      result = [];
    } else if (view !== 'Overview' && view !== 'All mail') {
      result = result.filter((email) => email.category.toLowerCase() === view.toLowerCase());
    } else if (view === 'Overview' && this.activeTab() !== 'All mail') {
      result = result.filter((email) => email.category === this.activeTab());
    }

    if (this.unreadOnly()) {
      result = result.filter((email) => email.unread);
    }

    const query = this.searchQuery().trim().toLowerCase();
    if (query) {
      result = result.filter((email) =>
        [email.sender, email.subject, email.excerpt, email.category, email.company ?? '']
          .join(' ')
          .toLowerCase()
          .includes(query),
      );
    }

    return result;
  });

  readonly unreadCount = computed(() => this.emails().filter((email) => email.unread).length);
  readonly firstJobApplication = computed(() => this.jobApplications()[0] ?? null);
  readonly inboxHeading = computed(() => {
    if (this.activeView() !== 'Overview') return this.activeView();
    return this.activeTab() === 'All mail' ? 'Your inbox' : this.activeTab();
  });

  private toastTimeout?: ReturnType<typeof setTimeout>;
  constructor() {
    this.refreshEmails();
  }

  selectView(view: string): void {
    this.activeView.set(view);
    this.activeTab.set('All mail');
    this.unreadOnly.set(false);
    this.selectedEmail.set(null);
    this.showCareerAssistant.set(false);
    this.showMailSettings.set(false);
    this.sidebarOpen.set(false);
    this.refreshEmails();
  }

  openCareerAssistant(): void {
    this.showCareerAssistant.set(true);
    this.showMailSettings.set(false);
    this.activeView.set('AI Career Assistant');
    this.selectedEmail.set(null);
    this.sidebarOpen.set(false);
  }

  openMailSettings(): void {
    this.showMailSettings.set(true);
    this.showCareerAssistant.set(false);
    this.activeView.set('Connected Accounts');
    this.selectedEmail.set(null);
    this.sidebarOpen.set(false);
  }

  selectTab(tab: string): void {
    this.activeView.set('Overview');
    this.activeTab.set(tab);
    this.selectedEmail.set(null);
    this.refreshEmails();
  }

  openEmail(email: MailMessage): void {
    this.emailService.markAsRead(email.id);
    this.selectedEmail.set(this.emails().find((message) => message.id === email.id) ?? email);
  }

  openEmailById(id: number): void {
    const email = this.emails().find((message) => message.id === id);
    if (email) this.openEmail(email);
  }

  closeReader(): void {
    this.selectedEmail.set(null);
  }

  toggleStar(email: MailMessage, event: Event): void {
    event.stopPropagation();
    this.emailService.toggleStar(email.id);
    if (this.selectedEmail()?.id === email.id) {
      this.selectedEmail.set(this.emails().find((message) => message.id === email.id) ?? null);
    }
    this.showToast(email.starred ? 'Removed from starred' : 'Added to starred');
  }

  setSearch(event: Event): void {
    this.searchQuery.set((event.target as HTMLInputElement).value);
    this.refreshEmails();
  }

  setComposeTo(event: Event): void {
    this.composeTo.set((event.target as HTMLInputElement).value);
  }

  setComposeSubject(event: Event): void {
    this.composeSubject.set((event.target as HTMLInputElement).value);
  }

  setComposeBody(event: Event): void {
    this.composeBody.set((event.target as HTMLTextAreaElement).value);
  }

  toggleUnreadFilter(): void {
    this.unreadOnly.update((value) => !value);
    this.refreshEmails();
  }

  refreshEmails(): void {
    const view = this.activeView();
    let category: string | undefined;
    let starred: boolean | undefined;

    if (view === 'Starred') starred = true;
    else if (
      view !== 'Overview' &&
      view !== 'All mail' &&
      view !== 'Action required' &&
      view !== 'Sent' &&
      view !== 'Drafts' &&
      view !== 'Snoozed' &&
      view !== 'Archive'
    ) {
      category = view;
    } else if (view === 'Overview' && this.activeTab() !== 'All mail') {
      category = this.activeTab();
    }

    this.emailService.loadEmails({
      category,
      starred,
      unread: this.unreadOnly() ? true : undefined,
      search: this.searchQuery(),
    });
  }

  jobStatusLabel(status: string): string {
    return status
      .toLowerCase()
      .replaceAll('_', ' ')
      .replace(/(^|\s)\S/g, (character) => character.toUpperCase());
  }

  jobDateParts(dateTime?: string): { day: string; month: string; detail: string } {
    if (!dateTime) {
      return { day: '—', month: 'TBD', detail: 'No upcoming event' };
    }
    const date = new Date(dateTime);
    return {
      day: String(date.getDate()).padStart(2, '0'),
      month: date.toLocaleDateString([], { month: 'short' }).toUpperCase(),
      detail: date.toLocaleString([], {
        weekday: 'short',
        hour: 'numeric',
        minute: '2-digit',
      }),
    };
  }

  categoryClass(category: MailCategory): string {
    return category.toLowerCase().replaceAll(' ', '-').replaceAll('&', 'and');
  }

  tabDotClass(tab: string): string {
    if (tab === 'All mail') return 'all';
    if (tab === 'Job applications') return 'job-applications';
    return tab.toLowerCase();
  }

  addCategory(): void {
    const name = window.prompt('What would you like to call your new category?');
    const category = name?.trim().slice(0, 28);
    if (!category) return;
    if (
      this.categories.some((item) => item.name.toLowerCase() === category.toLowerCase()) ||
      this.customCategories().some((item) => item.toLowerCase() === category.toLowerCase())
    ) {
      this.showToast('That category already exists.');
      return;
    }
    this.customCategories.update((items) => [...items, category]);
    this.showToast(`Created category: ${category}`);
  }

  openCompose(): void {
    this.composeOpen.set(true);
  }

  closeCompose(): void {
    this.composeOpen.set(false);
  }

  clearCompose(): void {
    this.composeTo.set('');
    this.composeSubject.set('');
    this.composeBody.set('');
  }

  toggleAccountMenu(): void {
    this.accountMenuOpen.update((v) => !v);
  }

  closeAccountMenu(): void {
    this.accountMenuOpen.set(false);
  }

  switchAccount(email: string): void {
    this.accounts.update((list) =>
      list.map((a) => ({ ...a, active: a.email === email })),
    );
    this.showToast(`Switched to ${email}`);
    this.closeAccountMenu();
  }

  addAccount(): void {
    const name  = window.prompt('Full name for the new account:')?.trim();
    const email = window.prompt('Email address:')?.trim();
    if (!name || !email) return;
    const initials = name.split(' ').map((w) => w[0]).join('').slice(0, 2).toUpperCase();
    this.accounts.update((list) => [
      ...list.map((a) => ({ ...a, active: false })),
      { name, email, initials, active: true },
    ]);
    this.showToast(`Added account: ${email}`);
    this.closeAccountMenu();
  }

  manageAccount(): void {
    this.showToast('Account management coming soon.');
    this.closeAccountMenu();
  }

  get activeAccount() {
    return this.accounts().find((a) => a.active) ?? this.accounts()[0];
  }

  sendMessage(event: Event): void {
    event.preventDefault();
    this.closeCompose();
    this.composeTo.set('');
    this.composeSubject.set('');
    this.composeBody.set('');
    this.showToast("Demo mode — your message wasn't sent.");
  }

  showToast(message: string): void {
    this.toastMessage.set(message);
    if (this.toastTimeout) clearTimeout(this.toastTimeout);
    this.toastTimeout = setTimeout(() => this.toastMessage.set(''), 2600);
  }
}

import { CommonModule } from '@angular/common';
import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { EmailService, MailAccountResponse } from './email.service';

@Component({
  selector: 'app-mail-settings',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './mail-settings.component.html',
  styleUrl: './mail-settings.component.css',
})
export class MailSettingsComponent implements OnInit {
  readonly accounts      = signal<MailAccountResponse[]>([]);
  readonly connecting    = signal(false);
  readonly syncing       = signal<number | null>(null);
  readonly errorMessage  = signal('');
  readonly successMessage = signal('');
  readonly showForm      = signal(false);

  // Form fields
  emailAddress = '';
  appPassword  = '';
  imapHost     = 'imap.gmail.com';
  imapPort     = 993;
  showPassword = false;

  constructor(private readonly emailService: EmailService) {}

  ngOnInit(): void {
    this.loadAccounts();
  }

  loadAccounts(): void {
    this.emailService.listMailAccounts().subscribe({
      next: (list) => this.accounts.set(list),
      error: () => {},
    });
  }

  detectHost(): void {
    const email = this.emailAddress.toLowerCase();
    if (email.endsWith('@gmail.com')) {
      this.imapHost = 'imap.gmail.com';
      this.imapPort = 993;
    } else if (email.endsWith('@outlook.com') || email.endsWith('@hotmail.com') || email.endsWith('@live.com')) {
      this.imapHost = 'imap-mail.outlook.com';
      this.imapPort = 993;
    } else if (email.endsWith('@yahoo.com')) {
      this.imapHost = 'imap.mail.yahoo.com';
      this.imapPort = 993;
    }
  }

  connect(): void {
    if (!this.emailAddress.trim() || !this.appPassword.trim()) {
      this.showError('Please fill in both email and app password.');
      return;
    }

    this.connecting.set(true);
    this.errorMessage.set('');

    this.emailService.connectMailAccount(
      this.emailAddress.trim(),
      this.imapHost.trim(),
      this.imapPort,
      this.appPassword.trim()
    ).subscribe({
      next: (account) => {
        this.connecting.set(false);
        this.accounts.update((list) => {
          const existing = list.findIndex((a) => a.id === account.id);
          return existing >= 0
            ? list.map((a) => a.id === account.id ? account : a)
            : [...list, account];
        });
        this.showSuccess(`Connected! Your inbox is syncing.`);
        this.showForm.set(false);
        this.emailAddress = '';
        this.appPassword  = '';
        // Reload emails
        this.emailService.loadEmails({});
      },
      error: (err) => {
        this.connecting.set(false);
        const msg = err.error?.detail || err.error?.message || 'Connection failed. Check your credentials and try again.';
        this.showError(msg);
      },
    });
  }

  sync(id: number): void {
    this.syncing.set(id);
    this.emailService.syncMailAccount(id).subscribe({
      next: (res) => {
        this.syncing.set(null);
        this.showSuccess(`Synced! ${res.newEmails} new email${res.newEmails !== 1 ? 's' : ''} fetched.`);
        this.emailService.loadEmails({});
      },
      error: () => {
        this.syncing.set(null);
        this.showError('Sync failed. Please try again.');
      },
    });
  }

  disconnect(id: number): void {
    if (!confirm('Disconnect this account? Your synced emails will remain.')) return;
    this.emailService.disconnectMailAccount(id).subscribe({
      next: () => {
        this.accounts.update((list) => list.filter((a) => a.id !== id));
        this.showSuccess('Account disconnected.');
      },
      error: () => this.showError('Failed to disconnect.'),
    });
  }

  private showError(msg: string): void {
    this.errorMessage.set(msg);
    this.successMessage.set('');
    setTimeout(() => this.errorMessage.set(''), 6000);
  }

  private showSuccess(msg: string): void {
    this.successMessage.set(msg);
    this.errorMessage.set('');
    setTimeout(() => this.successMessage.set(''), 4000);
  }
}

import { CommonModule } from '@angular/common';
import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { EmailService, CvProfileResponse, CoverLetterResponse } from './email.service';

@Component({
  selector: 'app-career-assistant',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './career-assistant.component.html',
  styleUrl: './career-assistant.component.css',
})
export class CareerAssistantComponent implements OnInit {
  readonly cvProfile = signal<CvProfileResponse | null>(null);
  readonly coverLetters = signal<CoverLetterResponse[]>([]);
  readonly currentLetter = signal<CoverLetterResponse | null>(null);
  readonly editMode = signal(false);
  editedContent = '';

  company = '';
  position = '';
  jobDescription = '';

  readonly uploadingCv = signal(false);
  readonly generating = signal(false);
  readonly errorMessage = signal('');
  readonly successMessage = signal('');
  readonly activeStep = signal<'upload' | 'generate' | 'view'>('upload');

  constructor(private readonly emailService: EmailService) {}

  ngOnInit(): void {
    this.loadCvProfile();
    this.loadCoverLetters();
  }

  loadCvProfile(): void {
    this.emailService.getCvProfile().subscribe({
      next: (profile) => {
        this.cvProfile.set(profile);
        if (profile) {
          this.activeStep.set('generate');
        }
      },
      error: () => this.showError('Failed to load CV profile.'),
    });
  }

  loadCoverLetters(): void {
    this.emailService.listCoverLetters().subscribe({
      next: (letters) => this.coverLetters.set(letters),
      error: () => {},
    });
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (!input.files || input.files.length === 0) return;

    const file = input.files[0];
    if (!file.name.endsWith('.pdf') && !file.name.endsWith('.docx')) {
      this.showError('Please upload a PDF or DOCX file.');
      return;
    }

    this.uploadingCv.set(true);
    this.errorMessage.set('');

    this.emailService.uploadCv(file).subscribe({
      next: (profile) => {
        this.cvProfile.set(profile);
        this.uploadingCv.set(false);
        this.showSuccess('CV uploaded successfully!');
        this.activeStep.set('generate');
      },
      error: (err) => {
        this.uploadingCv.set(false);
        const message = err.error?.detail || err.error?.message || 'Failed to upload CV. Please try again.';
        this.showError(message);
      },
    });
  }

  generateCoverLetter(): void {
    if (!this.company.trim() || !this.position.trim() || !this.jobDescription.trim()) {
      this.showError('Please fill in all fields.');
      return;
    }

    this.generating.set(true);
    this.errorMessage.set('');

    this.emailService
      .generateCoverLetter(this.company, this.position, this.jobDescription)
      .subscribe({
        next: (letter) => {
          this.generating.set(false);
          this.currentLetter.set(letter);
          this.coverLetters.update((letters) => [letter, ...letters]);
          this.activeStep.set('view');
          this.showSuccess('Cover letter generated!');
        },
        error: (err) => {
          this.generating.set(false);
          const message = err.error?.detail || err.error?.message || 'Failed to generate cover letter. Please try again.';
          this.showError(message);
        },
      });
  }

  viewLetter(letter: CoverLetterResponse): void {
    this.currentLetter.set(letter);
    this.activeStep.set('view');
    this.editMode.set(false);
  }

  startEdit(): void {
    const letter = this.currentLetter();
    if (!letter) return;
    this.editedContent = letter.content;
    this.editMode.set(true);
  }

  saveEdit(): void {
    const letter = this.currentLetter();
    if (!letter) return;

    this.emailService.updateCoverLetter(letter.id, this.editedContent).subscribe({
      next: (updated) => {
        this.currentLetter.set(updated);
        this.coverLetters.update((letters) =>
          letters.map((l) => (l.id === updated.id ? updated : l)),
        );
        this.editMode.set(false);
        this.showSuccess('Cover letter updated!');
      },
      error: () => this.showError('Failed to save changes.'),
    });
  }

  cancelEdit(): void {
    this.editMode.set(false);
  }

  deleteLetter(id: number): void {
    if (!confirm('Are you sure you want to delete this cover letter?')) return;

    this.emailService.deleteCoverLetter(id).subscribe({
      next: () => {
        this.coverLetters.update((letters) => letters.filter((l) => l.id !== id));
        if (this.currentLetter()?.id === id) {
          this.currentLetter.set(null);
          this.activeStep.set('generate');
        }
        this.showSuccess('Cover letter deleted.');
      },
      error: () => this.showError('Failed to delete cover letter.'),
    });
  }

  copyCoverLetter(): void {
    const letter = this.currentLetter();
    if (!letter) return;

    navigator.clipboard.writeText(letter.content).then(
      () => this.showSuccess('Cover letter copied to clipboard!'),
      () => this.showError('Failed to copy to clipboard.'),
    );
  }

  downloadDocx(): void {
    const letter = this.currentLetter();
    if (!letter) return;

    this.emailService.exportCoverLetterDocx(letter.id).subscribe({
      next: (blob) => {
        const fileName = `cover-letter-${letter.company}-${letter.position}`
          .toLowerCase()
          .replace(/[^a-z0-9]+/g, '-')
          .replace(/-+$/, '') + '.docx';

        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = fileName;
        a.click();
        URL.revokeObjectURL(url);
        this.showSuccess('Cover letter downloaded!');
      },
      error: () => this.showError('Failed to download cover letter.'),
    });
  }

  backToGenerate(): void {
    this.activeStep.set('generate');
    this.currentLetter.set(null);
    this.editMode.set(false);
  }

  startNew(): void {
    this.company = '';
    this.position = '';
    this.jobDescription = '';
    this.currentLetter.set(null);
    this.editMode.set(false);
    this.activeStep.set('generate');
  }

  private showError(message: string): void {
    this.errorMessage.set(message);
    this.successMessage.set('');
    setTimeout(() => this.errorMessage.set(''), 5000);
  }

  private showSuccess(message: string): void {
    this.successMessage.set(message);
    this.errorMessage.set('');
    setTimeout(() => this.successMessage.set(''), 3000);
  }
}

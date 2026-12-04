import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { App } from './app';

describe('App', () => {
  let http: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  function flushInitialRequests(total = 9): void {
    http.expectOne('http://localhost:8080/api/overview').flush({
      totalEmails: total,
      unreadEmails: 4,
      actionRequiredEmails: 5,
      activeJobApplications: 3,
      upcomingInterviews: 1,
    });
    http.expectOne('http://localhost:8080/api/job-applications').flush([]);
    http.expectOne((request) => request.url === 'http://localhost:8080/api/emails').flush([]);
  }

  it('renders the MailFlow dashboard', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    flushInitialRequests();
    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;
    expect(element.querySelector('h1')?.textContent).toContain('Good morning, Jordan');
    expect(element.textContent).toContain('MailFlow');
  });

  it('filters messages by smart category', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    flushInitialRequests();
    fixture.detectChanges();

    fixture.componentInstance.selectView('Job applications');
    fixture.detectChanges();
    http
      .expectOne(
        (request) =>
          request.url === 'http://localhost:8080/api/emails' &&
          request.params.get('category') === 'JOB_APPLICATIONS',
      )
      .flush([]);
    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;
    expect(element.textContent).toContain('Job applications');
  });

  it('loads its initial state from the API', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    flushInitialRequests(12);
    fixture.detectChanges();

    expect(fixture.componentInstance.overview()?.totalEmails).toBe(12);
  });
});

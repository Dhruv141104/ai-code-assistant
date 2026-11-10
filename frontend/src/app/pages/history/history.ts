import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';

import { ApiService } from '../../services/api.service';
import { ApiError, CodeSubmissionSummary } from '../../models/api.models';

@Component({
  selector: 'app-history',
  imports: [DatePipe, RouterLink],
  templateUrl: './history.html',
  styleUrl: './history.css'
})
export class History implements OnInit {
  private readonly api = inject(ApiService);
  private latestRequest = 0;

  protected readonly languages = [
    'Java', 'Python', 'JavaScript', 'TypeScript', 'C', 'C++', 'C#', 'Go', 'SQL', 'Other'
  ];

  protected readonly items = signal<CodeSubmissionSummary[]>([]);
  protected readonly language = signal('');
  protected readonly loading = signal(true);
  protected readonly errorMessage = signal<string | null>(null);
  protected readonly deletingId = signal<number | null>(null);

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    const requestNumber = ++this.latestRequest;
    this.loading.set(true);
    this.errorMessage.set(null);

    this.api.getSubmissions(this.language()).subscribe({
      next: data => {
        if (requestNumber !== this.latestRequest) {
          return; // a newer request was started, ignore this older answer
        }
        this.items.set(data);
        this.loading.set(false);
      },
      error: (err: HttpErrorResponse) => {
        if (requestNumber !== this.latestRequest) {
          return;
        }
        this.errorMessage.set(this.describeError(err));
        this.loading.set(false);
      }
    });
  }

  protected setLanguage(value: string): void {
    this.language.set(value);
    this.load();
  }

  protected remove(item: CodeSubmissionSummary): void {
    if (this.deletingId() !== null) {
      return;
    }
    const confirmed = confirm(
      `Delete submission #${item.id} and its ${item.analysisCount} analysis result(s)? This cannot be undone.`
    );
    if (!confirmed) {
      return;
    }

    this.deletingId.set(item.id);
    this.errorMessage.set(null);

    this.api.deleteSubmission(item.id).subscribe({
      next: () => {
        this.items.update(list => list.filter(i => i.id !== item.id));
        this.deletingId.set(null);
      },
      error: (err: HttpErrorResponse) => {
        this.errorMessage.set(this.describeError(err));
        this.deletingId.set(null);
      }
    });
  }

  private describeError(err: HttpErrorResponse): string {
    if (err.status === 0) {
      return 'Cannot reach the server. Check that the Spring Boot app is running.';
    }
    const body = err.error as ApiError | null;
    return body?.message ?? `Request failed (HTTP ${err.status}).`;
  }
}
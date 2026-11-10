import { Component, OnInit, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';

import { ApiService } from '../../services/api.service';
import { ApiError, CountItem, StatsResponse } from '../../models/api.models';

@Component({
  selector: 'app-dashboard',
  imports: [],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard implements OnInit {
  private readonly api = inject(ApiService);

  protected readonly stats = signal<StatsResponse | null>(null);
  protected readonly loading = signal(true);
  protected readonly errorMessage = signal<string | null>(null);

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.loading.set(true);
    this.errorMessage.set(null);

    this.api.getStats().subscribe({
      next: data => {
        this.stats.set(data);
        this.loading.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.errorMessage.set(this.describeError(err));
        this.loading.set(false);
      }
    });
  }

  protected barWidth(item: CountItem, items: CountItem[]): number {
    const max = Math.max(...items.map(i => i.count), 1);
    return Math.round((item.count / max) * 100);
  }

  private describeError(err: HttpErrorResponse): string {
    if (err.status === 0) {
      return 'Cannot reach the server. Check that the Spring Boot app is running and allows requests from this page (CORS).';
    }
    const body = err.error as ApiError | null;
    return body?.message ?? `Request failed (HTTP ${err.status}).`;
  }
}
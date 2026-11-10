import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';

import { ApiService } from '../../services/api.service';
import {
  AiAnalysis,
  AiDebugResult,
  AiOptimizationResult,
  AnalysisIssue,
  AnalysisResultResponse,
  AnalysisType,
  ApiError,
  CodeSubmissionResponse
} from '../../models/api.models';

@Component({
  selector: 'app-submission-detail',
  imports: [DatePipe, RouterLink],
  templateUrl: './submission-detail.html',
  styleUrl: './submission-detail.css'
})
export class SubmissionDetail implements OnInit {
  private readonly api = inject(ApiService);
  private readonly route = inject(ActivatedRoute);

  protected readonly submission = signal<CodeSubmissionResponse | null>(null);
  protected readonly loading = signal(true);
  protected readonly errorMessage = signal<string | null>(null);

  protected readonly running = signal<AnalysisType | null>(null);
  protected readonly actionError = signal<string | null>(null);
  protected readonly selectedId = signal<number | null>(null);

  protected readonly selected = computed(() => {
    const s = this.submission();
    const id = this.selectedId();
    if (!s || id === null) {
      return null;
    }
    return s.analysisResults.find(r => r.id === id) ?? null;
  });

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (!Number.isInteger(id) || id <= 0) {
      this.errorMessage.set('Invalid submission id.');
      this.loading.set(false);
      return;
    }

    this.loading.set(true);
    this.errorMessage.set(null);

    this.api.getSubmission(id).subscribe({
      next: data => {
        this.submission.set(data);
        this.loading.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.errorMessage.set(this.describeError(err));
        this.loading.set(false);
      }
    });
  }

  protected run(type: AnalysisType): void {
    const s = this.submission();
    if (!s || this.running() !== null) {
      return;
    }

    this.running.set(type);
    this.actionError.set(null);

    const call =
      type === 'ANALYSIS' ? this.api.analyze(s.id)
      : type === 'DEBUG' ? this.api.debug(s.id)
      : this.api.optimize(s.id);

    call.subscribe({
      next: result => {
        this.submission.update(current =>
          current ? { ...current, analysisResults: [...current.analysisResults, result] } : current
        );
        this.selectedId.set(result.id);
        this.running.set(null);
      },
      error: (err: HttpErrorResponse) => {
        this.actionError.set(this.describeError(err));
        this.running.set(null);
      }
    });
  }

  protected select(id: number): void {
    this.selectedId.set(id);
  }

  protected sortedResults(s: CodeSubmissionResponse): AnalysisResultResponse[] {
    return [...s.analysisResults].sort((a, b) => b.id - a.id);
  }

  // The backend stores one of three shapes in "result". These helpers pick the right type.
  protected asAnalysis(r: AnalysisResultResponse): AiAnalysis | null {
    return r.analysisType === 'ANALYSIS' ? (r.result as AiAnalysis | null) : null;
  }

  protected asDebug(r: AnalysisResultResponse): AiDebugResult | null {
    return r.analysisType === 'DEBUG' ? (r.result as AiDebugResult | null) : null;
  }

  protected asOptimization(r: AnalysisResultResponse): AiOptimizationResult | null {
    return r.analysisType === 'OPTIMIZATION' ? (r.result as AiOptimizationResult | null) : null;
  }

  protected issueGroups(a: AiAnalysis): { title: string; items: AnalysisIssue[] }[] {
    return [
      { title: 'Bugs', items: a.bugs ?? [] },
      { title: 'Code quality issues', items: a.qualityIssues ?? [] },
      { title: 'Performance issues', items: a.performanceIssues ?? [] },
      { title: 'Security issues', items: a.securityIssues ?? [] }
    ].filter(group => group.items.length > 0);
  }

  private describeError(err: HttpErrorResponse): string {
    if (err.status === 0) {
      return 'Cannot reach the server. Check that the Spring Boot app is running.';
    }
    const body = err.error as ApiError | null;
    return body?.message ?? `Request failed (HTTP ${err.status}).`;
  }
}
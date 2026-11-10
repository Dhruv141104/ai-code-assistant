import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  AnalysisResultResponse,
  CodeSubmissionRequest,
  CodeSubmissionResponse,
  CodeSubmissionSummary,
  StatsResponse
} from '../models/api.models';

export const API_BASE_URL = 'http://localhost:8080/api';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  getStats(): Observable<StatsResponse> {
    return this.http.get<StatsResponse>(`${API_BASE_URL}/stats`);
  }

  getSubmissions(language?: string): Observable<CodeSubmissionSummary[]> {
    let params = new HttpParams();
    if (language && language.trim()) {
      params = params.set('language', language.trim());
    }
    return this.http.get<CodeSubmissionSummary[]>(`${API_BASE_URL}/submissions`, { params });
  }

  getSubmission(id: number): Observable<CodeSubmissionResponse> {
    return this.http.get<CodeSubmissionResponse>(`${API_BASE_URL}/submissions/${id}`);
  }

  createSubmission(request: CodeSubmissionRequest): Observable<CodeSubmissionResponse> {
    return this.http.post<CodeSubmissionResponse>(`${API_BASE_URL}/submissions`, request);
  }

  deleteSubmission(id: number): Observable<void> {
    return this.http.delete<void>(`${API_BASE_URL}/submissions/${id}`);
  }

  analyze(id: number): Observable<AnalysisResultResponse> {
    return this.http.post<AnalysisResultResponse>(`${API_BASE_URL}/submissions/${id}/analyze`, {});
  }

  debug(id: number): Observable<AnalysisResultResponse> {
    return this.http.post<AnalysisResultResponse>(`${API_BASE_URL}/submissions/${id}/debug`, {});
  }

  optimize(id: number): Observable<AnalysisResultResponse> {
    return this.http.post<AnalysisResultResponse>(`${API_BASE_URL}/submissions/${id}/optimize`, {});
  }
}
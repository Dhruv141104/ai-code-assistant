import { Component, inject, signal } from '@angular/core';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';

import { ApiService } from '../../services/api.service';
import { ApiError, CodeSubmissionRequest } from '../../models/api.models';

// Rejects empty values and values that contain only spaces (like Java's @NotBlank)
function notBlank(control: AbstractControl): ValidationErrors | null {
  const value = control.value;
  return typeof value === 'string' && value.trim().length > 0 ? null : { notBlank: true };
}

@Component({
  selector: 'app-submit',
  imports: [ReactiveFormsModule],
  templateUrl: './submit.html',
  styleUrl: './submit.css'
})
export class Submit {
  private readonly api = inject(ApiService);
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);

  protected readonly languages = [
    'Java', 'Python', 'JavaScript', 'TypeScript', 'C', 'C++', 'C#', 'Go', 'SQL', 'Other'
  ];

  protected readonly form = this.fb.nonNullable.group({
    programmingLanguage: ['Java', [notBlank, Validators.maxLength(50)]],
    sourceCode: ['', [notBlank, Validators.maxLength(20000)]],
    problemDescription: ['', [Validators.maxLength(2000)]],
    errorMessage: ['', [Validators.maxLength(5000)]]
  });

  protected readonly saving = signal(false);
  protected readonly errorMessage = signal<string | null>(null);

  protected invalid(name: 'programmingLanguage' | 'sourceCode' | 'problemDescription' | 'errorMessage'): boolean {
    const control = this.form.controls[name];
    return control.invalid && (control.touched || control.dirty);
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    const request: CodeSubmissionRequest = {
      programmingLanguage: value.programmingLanguage.trim(),
      sourceCode: value.sourceCode,
      problemDescription: value.problemDescription.trim() || undefined,
      errorMessage: value.errorMessage.trim() || undefined
    };

    this.saving.set(true);
    this.errorMessage.set(null);

    this.api.createSubmission(request).subscribe({
      next: response => {
        this.saving.set(false);
        this.router.navigate(['/submissions', response.id]);
      },
      error: (err: HttpErrorResponse) => {
        this.errorMessage.set(this.describeError(err));
        this.saving.set(false);
      }
    });
  }

  private describeError(err: HttpErrorResponse): string {
    if (err.status === 0) {
      return 'Cannot reach the server. Check that the Spring Boot app is running.';
    }
    const body = err.error as ApiError | null;
    if (body?.fieldErrors) {
      return Object.values(body.fieldErrors).join(' ');
    }
    return body?.message ?? `Request failed (HTTP ${err.status}).`;
  }
}
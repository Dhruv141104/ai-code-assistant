// Requests
export interface CodeSubmissionRequest {
  programmingLanguage: string;
  sourceCode: string;
  problemDescription?: string;
  errorMessage?: string;
}

// Submissions 
export interface CodeSubmissionSummary {
  id: number;
  programmingLanguage: string;
  codePreview: string;
  analysisCount: number;
  createdAt: string;
}

export interface CodeSubmissionResponse {
  id: number;
  programmingLanguage: string;
  sourceCode: string;
  problemDescription: string | null;
  errorMessage: string | null;
  createdAt: string;
  analysisResults: AnalysisResultResponse[];
}

// AI results
export type AnalysisType = 'ANALYSIS' | 'DEBUG' | 'OPTIMIZATION';

export interface AnalysisIssue {
  title: string;
  description: string;
  severity: 'LOW' | 'MEDIUM' | 'HIGH';
}

export interface AiAnalysis {
  qualityScore: number | null;
  timeComplexity: string | null;
  spaceComplexity: string | null;
  summary: string | null;
  bugs: AnalysisIssue[];
  qualityIssues: AnalysisIssue[];
  performanceIssues: AnalysisIssue[];
  securityIssues: AnalysisIssue[];
  suggestions: string[];
}

export interface AiDebugResult {
  errorExplanation: string | null;
  possibleCause: string | null;
  problematicSection: string | null;
  suggestedFix: string | null;
  fixedCode: string | null;
  whyFixWorks: string | null;
}

export interface AiOptimizationResult {
  identifiedProblem: string | null;
  optimizedApproach: string | null;
  optimizedCode: string | null;
  originalTimeComplexity: string | null;
  optimizedTimeComplexity: string | null;
  originalSpaceComplexity: string | null;
  optimizedSpaceComplexity: string | null;
  explanation: string | null;
}

export interface AnalysisResultResponse {
  id: number;
  analysisType: AnalysisType;
  timeComplexity: string | null;
  spaceComplexity: string | null;
  qualityScore: number | null;
  result: AiAnalysis | AiDebugResult | AiOptimizationResult | null;
  createdAt: string;
}

//Stats
export interface CountItem {
  label: string;
  count: number;
}

export interface StatsResponse {
  totalSubmissions: number;
  totalAnalyses: number;
  averageQualityScore: number | null;
  analysesByType: CountItem[];
  submissionsByLanguage: CountItem[];
  timeComplexityDistribution: CountItem[];
}

// Errors
export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  fieldErrors: Record<string, string> | null;
}
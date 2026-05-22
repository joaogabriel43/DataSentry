export interface ValidationViolation {
  id: number;
  runId: number;
  primaryKeyValue: string;
  violatedValue: string;
  detectedAt: string;
}

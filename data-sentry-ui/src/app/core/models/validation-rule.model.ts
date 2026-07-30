export interface ValidationRule {
  table: string;
  column: string;
  ruleType: string;
  severity: string;
  min?: number;
  max?: number;
  pattern?: string;
  zScoreThreshold?: number;
  windowDays?: number;
  alertThreshold?: number;
  dateColumn?: string;
}

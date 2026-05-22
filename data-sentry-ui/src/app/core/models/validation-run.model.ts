export interface ValidationRun {
  id: number;
  tableName: string;
  ruleType: string;
  columnName: string;
  severity: string;
  status: string;
  startedAt: string;
  finishedAt: string | null;
  totalChecked: number | null;
  totalViolations: number | null;
}

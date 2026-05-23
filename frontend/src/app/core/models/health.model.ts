export interface HealthResponse {
  status: 'UP' | 'DOWN' | 'DEGRADED';
  version: string;
  environment: string;
  timestamp: string;
  system: SystemInfo;
}

export interface SystemInfo {
  javaVersion: string;
  uptimeSeconds: number;
  totalMemoryMb: number;
  freeMemoryMb: number;
  availableProcessors: number;
}

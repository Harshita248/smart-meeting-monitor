import { Component, OnDestroy, OnInit } from '@angular/core';
import { Subject, takeUntil } from 'rxjs';

import { ApiService } from '../../../../core/services/api.service';
import { WebSocketService, WsConnectionState } from '../../../../core/services/websocket.service';
import { ApiResponse } from '../../../../core/models/api-response.model';
import { HealthResponse } from '../../../../core/models/health.model';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss'],
})
export class DashboardComponent implements OnInit, OnDestroy {
  health: HealthResponse | null = null;
  wsState: WsConnectionState = 'DISCONNECTED';
  loading = false;
  error: string | null = null;

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly apiService: ApiService,
    private readonly wsService: WebSocketService
  ) {}

  ngOnInit(): void {
    this.loadHealth();
    this.initWebSocket();
  }

  loadHealth(): void {
    this.loading = true;
    this.error = null;

    this.apiService
      .get<HealthResponse>('/health')
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (response: ApiResponse<HealthResponse>) => {
          this.health = response.data;
          this.loading = false;
        },
        error: (err) => {
          this.error =
            'Cannot reach the backend. Make sure the Spring Boot server is running on :8080.';
          this.loading = false;
          console.error('[Dashboard] Health check failed:', err);
        },
      });
  }

  private initWebSocket(): void {
    this.wsService.connectionState
      .pipe(takeUntil(this.destroy$))
      .subscribe(state => (this.wsState = state));

    // Uncomment once the backend WebSocket endpoint is confirmed up:
    // this.wsService.connect();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
    this.wsService.disconnect();
  }
}

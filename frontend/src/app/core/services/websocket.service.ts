import { Injectable, OnDestroy } from '@angular/core';
import { Client, IMessage, StompSubscription } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { BehaviorSubject, Observable, Subject } from 'rxjs';

import { environment } from '../../../environments/environment';

export type WsConnectionState = 'CONNECTING' | 'CONNECTED' | 'DISCONNECTED' | 'ERROR';

/**
 * Singleton WebSocket service backed by STOMP over SockJS.
 *
 * Usage:
 *   wsService.connect();
 *   wsService.subscribe<MeetingEvent>('/topic/meeting.participants')
 *     .pipe(takeUntil(destroy$))
 *     .subscribe(event => console.log(event));
 *   wsService.publish('/app/meeting.join', payload);
 */
@Injectable({ providedIn: 'root' })
export class WebSocketService implements OnDestroy {
  private client!: Client;

  private readonly connectionState$ =
    new BehaviorSubject<WsConnectionState>('DISCONNECTED');

  private readonly subscriptions = new Map<string, StompSubscription>();

  get connectionState(): Observable<WsConnectionState> {
    return this.connectionState$.asObservable();
  }

  connect(): void {
    if (this.client?.active) {
      return;
    }

    this.client = new Client({
      webSocketFactory: () => new SockJS(environment.wsUrl),
      reconnectDelay: 5000,
      heartbeatIncoming: 10_000,
      heartbeatOutgoing: 10_000,
      debug: environment.production ? () => {} : (msg) => console.debug('[STOMP]', msg),
      onConnect: () => this.connectionState$.next('CONNECTED'),
      onDisconnect: () => this.connectionState$.next('DISCONNECTED'),
      onStompError: (frame) => {
        console.error('[STOMP] Broker error:', frame);
        this.connectionState$.next('ERROR');
      },
    });

    this.connectionState$.next('CONNECTING');
    this.client.activate();
  }

  subscribe<T>(destination: string): Observable<T> {
    const subject = new Subject<T>();

    const sub = this.client.subscribe(destination, (message: IMessage) => {
      try {
        subject.next(JSON.parse(message.body) as T);
      } catch {
        console.error('[STOMP] Failed to parse message body:', message.body);
      }
    });

    this.subscriptions.set(destination, sub);
    return subject.asObservable();
  }

  publish(destination: string, body: unknown): void {
    if (!this.client?.active) {
      console.warn('[STOMP] Not connected — cannot publish to:', destination);
      return;
    }
    this.client.publish({ destination, body: JSON.stringify(body) });
  }

  unsubscribe(destination: string): void {
    this.subscriptions.get(destination)?.unsubscribe();
    this.subscriptions.delete(destination);
  }

  disconnect(): void {
    this.subscriptions.forEach(sub => sub.unsubscribe());
    this.subscriptions.clear();
    this.client?.deactivate();
    this.connectionState$.next('DISCONNECTED');
  }

  ngOnDestroy(): void {
    this.disconnect();
  }
}

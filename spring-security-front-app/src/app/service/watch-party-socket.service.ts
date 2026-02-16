import { Injectable } from '@angular/core';
import { Client, IMessage } from '@stomp/stompjs';
import * as SockJS from 'sockjs-client';
import { Router } from '@angular/router';
import { ConfigService } from './config.service';

type PlayMessage = { postId: number };

@Injectable({ providedIn: 'root' })
export class WatchPartySocketService {
  private client?: Client;
  private subscribedRoomId?: string;

  constructor(private router: Router, private config: ConfigService) {}

  connect(roomId: string) {
    const baseUrl = this.config.getApiUrl();

    if (this.client?.active && this.subscribedRoomId === roomId) return;

    this.client = new Client({
      webSocketFactory: () => new SockJS(`${baseUrl}/ws`),
      reconnectDelay: 2000,
      debug: () => {}
    });

    this.client.onConnect = () => {
      this.subscribedRoomId = roomId;

      this.client?.subscribe(`/topic/wp/${roomId}`, (m: IMessage) => {
        const payload = JSON.parse(m.body) as PlayMessage;
        this.router.navigate(['/post', payload.postId]);
      });
    };

    this.client.activate();
  }

  sendPlay(roomId: string, postId: number) {
    this.client?.publish({
      destination: `/app/wp/${roomId}/play`,
      body: JSON.stringify({ postId }),
    });
  }

  disconnect() {
    this.client?.deactivate();
    this.client = undefined;
    this.subscribedRoomId = undefined;
  }
}
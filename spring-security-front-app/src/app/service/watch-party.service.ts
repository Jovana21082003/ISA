import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ConfigService } from './config.service';

export interface CreateRoomResponse {
  roomId: string;
}

export interface RoomInfoResponse {
  roomId: string;
  owner: string;
}

@Injectable({
  providedIn: 'root'
})
export class WatchPartyService {

  private readonly BASE_URL: string;

  constructor(
    private http: HttpClient,
    private configService: ConfigService
  ) {
    this.BASE_URL = this.configService.getApiUrl() + '/api/watch-party';
  }

  createRoom(): Observable<CreateRoomResponse> {
    const token = localStorage.getItem('jwt');
    const headers = new HttpHeaders({
      Authorization: `Bearer ${token}`
    });

    return this.http.post<CreateRoomResponse>(
      this.BASE_URL,
      {},
      { headers }
    );
  }

  getRoom(roomId: string): Observable<RoomInfoResponse> {
    return this.http.get<RoomInfoResponse>(`${this.BASE_URL}/${roomId}`);
  }
}
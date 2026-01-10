import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ConfigService } from './config.service';
import { Comment } from '../model/comment.model';

@Injectable({
  providedIn: 'root'
})
export class CommentService {

  private readonly API_URL: string;

  constructor(
    private http: HttpClient,
    private configService: ConfigService
  ) {
    this.API_URL = this.configService.getApiUrl() + '/api/posts';
  }

  getComments(postId: number, page = 0, size = 5): Observable<any> {
    return this.http.get<any>(
      `${this.API_URL}/${postId}/comments?page=${page}&size=${size}`
    );
  }

  addComment(postId: number, text: string): Observable<Comment> {
    const token = localStorage.getItem('accessToken');
    const headers = new HttpHeaders({
      'Authorization': `Bearer ${token}`
    });

    return this.http.post<Comment>(
      `${this.API_URL}/${postId}/comments`,
      { text },
      { headers }
    );
  }
}

import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ConfigService } from './config.service';
import { Post, PostRequest } from '../model/post.model';
import { PopularPost } from '../model/popular-post';

@Injectable({
  providedIn: 'root'
})
export class PostService {

  private readonly API_URL: string;

  constructor(
    private http: HttpClient,
    private configService: ConfigService
  ) {
    this.API_URL = this. configService.getApiUrl() + '/api/posts';
  }

  createPost(postData: PostRequest, thumbnail: File, video: File, scheduledAt?: string): Observable<Post> {
    const formData = new FormData();
    formData.append('title', postData.title);
    formData.append('description', postData. description);

    if (postData.tags && postData.tags.length > 0) {
      formData.append('tags', JSON.stringify(postData.tags));
    }

    if (postData. location) {
      formData.append('location', postData. location);
    }
     if (scheduledAt) {
    formData.append('scheduledAt', scheduledAt); // npr "2026-02-15T20:30"
  }

    formData. append('thumbnail', thumbnail);
    formData.append('video', video);

    return this.http.post<Post>(this. API_URL, formData, {
      headers: this.getAuthHeaders()
    });
  }

  getAllPosts(): Observable<Post[]> {
    return this.http.get<Post[]>(this.API_URL);
  }

  getPostById(id: number): Observable<Post> {
    const token = localStorage.getItem('jwt');
    if (token) {
      return this. http.get<Post>(`${this.API_URL}/${id}`, {
        headers: this.getAuthHeaders()
      });
    }
    return this.http.get<Post>(`${this.API_URL}/${id}`);
  }

  getThumbnail(id: number): Observable<Blob> {
    return this.http.get(`${this.API_URL}/${id}/thumbnail`, {
      responseType: 'blob'
    });
  }

  getVideo(id: number): Observable<Blob> {
    return this.http.get(`${this.API_URL}/${id}/video`, {
      responseType:  'blob'
    });
  }

  getUserPosts(userId: number): Observable<Post[]> {
    return this.http.get<Post[]>(`${this.API_URL}/user/${userId}`);
  }

  likePost(postId: number): Observable<void> {
    return this.http.post<void>(`${this.API_URL}/${postId}/likes`, {}, {
      headers:  this.getAuthHeaders()
    });
  }

  unlikePost(postId: number): Observable<void> {
    return this.http.delete<void>(`${this.API_URL}/${postId}/likes`, {
      headers: this.getAuthHeaders()
    });
  }

  incrementViewCount(postId: number): Observable<void> {
    return this.http.post<void>(`${this.API_URL}/${postId}/views`, {});
  }

  getWatchInfo(id: number): Observable<any> {
    return this.http.get<any>(`${this.API_URL}/${id}/watch-info`, {
      headers: this.getAuthHeaders()
    });
  }

  getHlsMasterUrl(id: number): string {
    return `${this.API_URL}/${id}/hls/master.m3u8`;
  }
  private getAuthHeaders(): HttpHeaders {
    const token = localStorage. getItem('jwt');
    return new HttpHeaders({
      'Authorization': `Bearer ${token}`
    });
  }

getPopularPosts(): Observable<PopularPost[]> {
  return this.http.get<PopularPost[]>(`http://localhost:8082/api/posts/popular`);
}

}

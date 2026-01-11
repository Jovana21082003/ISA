import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ConfigService } from './config.service';
import { Post, PostRequest } from '../model/post.model';

@Injectable({
  providedIn: 'root'
})
export class PostService {

  private readonly API_URL: string;

  constructor(
    private http: HttpClient,
    private configService: ConfigService
  ) {
    this.API_URL = this.configService.getApiUrl() + '/api/posts';
  }

  createPost(postData: PostRequest, thumbnail: File, video: File): Observable<Post> {
    const formData = new FormData();
    formData.append('title', postData.title);
    formData.append('description', postData.description);

    if (postData.tags && postData.tags.length > 0) {
      formData.append('tags', JSON.stringify(postData.tags));
    }

    if (postData.location) {
      formData.append('location', postData.location);
    }

    formData.append('thumbnail', thumbnail);
    formData.append('video', video);

    const token = localStorage.getItem('accessToken');
    const headers = new HttpHeaders({
      'Authorization': `Bearer ${token}`
    })

    return this.http.post<Post>(this.API_URL, formData, { headers });
  }

  getAllPosts(): Observable<Post[]> {
    const token = localStorage.getItem('accessToken');
    const headers = new HttpHeaders({
      'Authorization': `Bearer ${token}`
    });
    return this.http.get<Post[]>(this.API_URL, { headers });
  }

  getPostById(id: number): Observable<Post> {
    const token = localStorage.getItem('accessToken');
    const headers = new HttpHeaders({
      'Authorization': `Bearer ${token}`
    });
    return this.http.get<Post>(`${this.API_URL}/${id}`, { headers });
  }

  getThumbnail(id: number): Observable<Blob> {
    const token = localStorage.getItem('accessToken');
    const headers = new HttpHeaders({
      'Authorization': `Bearer ${token}`
    });
    return this.http.get(`${this.API_URL}/${id}/thumbnail`, {
      headers,
      responseType: 'blob'
    });
  }

  getVideo(id: number): Observable<Blob> {
    const token = localStorage.getItem('accessToken');
    const headers = new HttpHeaders({
      'Authorization': `Bearer ${token}`
    });
    return this.http.get(`${this.API_URL}/${id}/video`, {
      headers,
      responseType: 'blob'
    });
  }

  getUserPosts(userId: number): Observable<Post[]> {
    const token = localStorage.getItem('accessToken');
    const headers = new HttpHeaders({
      'Authorization': `Bearer ${token}`
    });
    return this.http.get<Post[]>(`${this.API_URL}/user/${userId}`, { headers });
  }

likePost(postId: number): Observable<void> {
  const token = localStorage.getItem('accessToken');
  const headers = new HttpHeaders({
    'Authorization': `Bearer ${token}`
  });
  return this.http.post<void>(`${this.API_URL}/${postId}/likes`, {}, { headers });
}

unlikePost(postId: number): Observable<void> {
  const token = localStorage.getItem('accessToken');
  const headers = new HttpHeaders({
    'Authorization': `Bearer ${token}`
  });
  return this.http.delete<void>(`${this.API_URL}/${postId}/likes`, { headers });
}


}


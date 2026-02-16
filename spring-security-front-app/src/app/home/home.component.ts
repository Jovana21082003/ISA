import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { DomSanitizer, SafeUrl } from '@angular/platform-browser';
import { PostService } from '../service/post.service';
import { AuthService } from '../service/auth.service';
import { Post } from '../model/post.model';
import { PopularPost } from '../model/popular-post';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css']
})
export class HomeComponent implements OnInit {

  posts: Post[] = [];
  popularPosts: PopularPost[] = [];
  isLoading = true;
  isPopularLoading = false;
  errorMessage: string | null = null;
  thumbnailUrls: Map<number, SafeUrl> = new Map();

  constructor(
    private postService: PostService,
    private router: Router,
    private sanitizer: DomSanitizer,
    public authService: AuthService
  ) {}

isLogged = false;

ngOnInit(): void {
  this.isLogged = this.authService.isLoggedIn();
  this.loadPosts();

  if (this.isLogged) {
    this.loadPopularPosts();
  }
}

loadPopularPosts(): void {
  this.isPopularLoading = true;
  console.log('CALLING /popular...');

  this.postService.getPopularPosts().subscribe({
    next: (popular) => {
      console.log('POPULAR RESPONSE:', popular);
      this.popularPosts = popular ?? [];
      this.isPopularLoading = false;
    },
    error: (err) => {
      console.error('POPULAR ERROR:', err);
      this.isPopularLoading = false;
    }
  });
}


  loadPosts(): void {
    this.isLoading = true;
    this.postService.getAllPosts().subscribe({
      next: (posts) => {
        this.posts = posts;
        this.isLoading = false;
        this.loadThumbnails();
      },
      error: (error) => {
        this. errorMessage = 'Failed to load posts';
        this.isLoading = false;
        console.error('Error loading posts:', error);
      }
    });
  }

  loadThumbnails(): void {
    this.posts.forEach(post => {
      this.postService.getThumbnail(post.id).subscribe({
        next: (blob) => {
          const objectURL = URL.createObjectURL(blob);
          this.thumbnailUrls.set(post.id, this.sanitizer.bypassSecurityTrustUrl(objectURL));
        },
        error: (error) => {
          console. error('Error loading thumbnail:', error);
        }
      });
    });
  }

  getThumbnailUrl(postId: number): SafeUrl | undefined {
    return this.thumbnailUrls.get(postId);
  }

  viewPost(postId: number): void {
    this.router.navigate(['/post', postId]);
  }

  createPost(): void {
    this.router.navigate(['/create-post']);
  }

  goToLogin(): void {
    this.router.navigate(['/login']);
  }

  goToSignup(): void {
    this.router.navigate(['/signup']);
  }

  formatDate(dateValue: any): string {
    if (Array.isArray(dateValue)) {
      const [y, mo, d, h = 0, mi = 0, s = 0] = dateValue;
      const date = new Date(y, (mo ??  1) - 1, d ??  1, h, mi, s);
      return date.toLocaleDateString() + ' ' + date.toLocaleTimeString();
    }
    return '';
  }

  formatFileSize(bytes: number): string {
    if (bytes < 1024) return bytes + ' B';
    if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(2) + ' KB';
    return (bytes / (1024 * 1024)).toFixed(2) + ' MB';
  }
}
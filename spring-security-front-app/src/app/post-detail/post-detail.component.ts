import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { DomSanitizer, SafeUrl } from '@angular/platform-browser';
import { PostService } from '../service/post.service';
import { Post } from '../model/post.model';

@Component({
  selector: 'app-post-detail',
  templateUrl: './post-detail.component.html',
  styleUrls: ['./post-detail.component.css']
})
export class PostDetailComponent implements OnInit {

  post: Post | null = null;
  isLoading = true;
  errorMessage: string | null = null;
  videoUrl: SafeUrl | null = null;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private postService: PostService,
    private sanitizer: DomSanitizer
  ) { }

  ngOnInit(): void {
    const postId = Number(this.route.snapshot.paramMap.get('id'));
    if (postId) {
      this.loadPost(postId);
    }
  }

  loadPost(id: number): void {
    this.isLoading = true;
    this.postService.getPostById(id).subscribe({
      next: (post) => {
        this.post = post;
        this.isLoading = false;
        this.loadVideo(id);
      },
      error: (error) => {
        this.errorMessage = 'Failed to load post';
        this.isLoading = false;
        console.error('Error loading post:', error);
      }
    });
  }

  loadVideo(id: number): void {
    this.postService.getVideo(id).subscribe({
      next: (blob) => {
        const objectURL = URL.createObjectURL(blob);
        this.videoUrl = this.sanitizer.bypassSecurityTrustUrl(objectURL);
      },
      error: (error) => {
        console.error('Error loading video:', error);
      }
    });
  }

  getVideoUrl(): SafeUrl | null {
    return this.videoUrl;
  }

  goBack(): void {
    this.router.navigate(['/posts']);
  }

  formatDate(dateString: string): string {
    const date = new Date(dateString);
    return date.toLocaleDateString() + ' ' + date.toLocaleTimeString();
  }

  formatFileSize(bytes: number): string {
    if (bytes < 1024) return bytes + ' B';
    if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(2) + ' KB';
    return (bytes / (1024 * 1024)).toFixed(2) + ' MB';
  }
}


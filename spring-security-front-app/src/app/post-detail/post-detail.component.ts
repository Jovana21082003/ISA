import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { DomSanitizer, SafeUrl } from '@angular/platform-browser';
import { MatSnackBar } from '@angular/material/snack-bar';
import { PostService } from '../service/post.service';
import { AuthService } from '../service/auth.service';
import { Post } from '../model/post.model';
import { CommentService } from '../service/comment.service';
import { Comment } from '../model/comment.model';
import { FormControl, Validators } from '@angular/forms';

@Component({
  selector: 'app-post-detail',
  templateUrl: './post-detail.component.html',
  styleUrls: ['./post-detail.component.css']
})
export class PostDetailComponent implements OnInit {

  post:  Post | null = null;
  isLoading = true;
  errorMessage: string | null = null;
  videoUrl: SafeUrl | null = null;

  comments: Comment[] = [];
  commentsPage = 0;
  commentsSize = 5;
  hasMoreComments = true;
  isLikeLoading = false;

  commentControl = new FormControl('', [
    Validators.required,
    Validators. maxLength(1000)
  ]);

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private postService: PostService,
    private commentService: CommentService,
    private sanitizer: DomSanitizer,
    private snackBar: MatSnackBar,
    public authService: AuthService
  ) { }

  ngOnInit(): void {
    const postId = Number(this.route. snapshot.paramMap. get('id'));
    if (postId) {
      this.incrementViewCount(postId);
      this.loadPost(postId);
      this.loadComments(postId);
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
      error:  (error) => {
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
    this.router.navigate(['/']);
  }

  formatDate(dateValue: any): string {
    if (Array.isArray(dateValue)) {
      const [y, mo, d, h = 0, mi = 0, s = 0] = dateValue;
      const date = new Date(y, (mo ??  1) - 1, d ??  1, h, mi, s);
      return date.toLocaleDateString() + ' ' + date.toLocaleTimeString();
    }
    const date = new Date(dateValue);
    return date.toLocaleDateString() + ' ' + date.toLocaleTimeString();
  }

  formatFileSize(bytes: number): string {
    if (bytes < 1024) return bytes + ' B';
    if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(2) + ' KB';
    return (bytes / (1024 * 1024)).toFixed(2) + ' MB';
  }

  loadComments(postId: number): void {
    this.commentService.getComments(postId, this.commentsPage, this.commentsSize)
      .subscribe({
        next: (response) => {
          this.comments = response.content;
          this. hasMoreComments = ! response.last;
        },
        error:  (error) => {
          console.error('Error loading comments:', error);
        }
      });
  }

  loadMoreComments(): void {
    if (! this.post) return;

    this.commentsPage++;
    this.commentService.getComments(this.post. id, this.commentsPage, this. commentsSize)
      .subscribe({
        next: (response) => {
          this.comments = [...this.comments, ...response.content];
          this.hasMoreComments = ! response.last;
        },
        error: (error) => {
          console. error('Error loading more comments:', error);
        }
      });
  }

  // provera pre dodavanja komentara
  addComment(): void {
    if (! this.authService.isLoggedIn()) {
      this.showLoginRequired('Login to leave comments on posts');
      return;
    }

    if (! this.post || this.commentControl.invalid) return;

    this.commentService.addComment(this.post.id, this. commentControl.value!)
      .subscribe({
        next: () => {
          this.commentControl.reset();
          this.commentsPage = 0;
          this. loadComments(this.post! .id);
        },
        error:  (err) => {
          console.error('Add comment failed:', err);
          if (err.status === 401 || err.status === 403) {
            this.showLoginRequired('Login to leave comments on posts');
            } else if (err.status === 429) {
            this.snackBar.open(
              'You reached the limit for commenting',
              'Close',
              {
                duration: 5000,
                horizontalPosition: 'center',
                verticalPosition: 'bottom',
              }
            );
          } else {
            this.snackBar.open(
              'Error while commenting',
              'Close',
              {
                duration: 5000,
                horizontalPosition: 'center',
                verticalPosition: 'bottom',
              }
            );
          }
        }
      });
  }

  // provera pre lajkovanja
  toggleLike(): void {
    if (!this.authService.isLoggedIn()) {
      this.showLoginRequired('Login to like posts');
      return;
    }

    if (! this.post || this.isLikeLoading) return;

    const postId = this.post.id;
    this.isLikeLoading = true;

    if (this.post. likedByMe) {
      this.postService.unlikePost(postId).subscribe({
        next:  () => {
          this.post! .likedByMe = false;
          this.post!. likeCount = Math.max(0, (this.post!. likeCount ??  0) - 1);
          this.isLikeLoading = false;
        },
        error:  (err) => {
          console.error('Unlike failed', err);
          this.isLikeLoading = false;
          if (err.status === 401 || err.status === 403) {
            this.showLoginRequired('Login to like posts.');
          }
        }
      });
    } else {
      this. postService.likePost(postId).subscribe({
        next: () => {
          this.post!.likedByMe = true;
          this.post! .likeCount = (this.post!. likeCount ?? 0) + 1;
          this. isLikeLoading = false;
        },
        error: (err) => {
          console. error('Like failed', err);
          this.isLikeLoading = false;
          if (err.status === 401 || err.status === 403) {
            this.showLoginRequired('Login to like posts');
          }
        }
      });
    }
  }

  // za prikaz poruke
  private showLoginRequired(message: string): void {
    const snackBarRef = this.snackBar.open(message, 'Log in', {
      duration: 5000,
      horizontalPosition: 'center',
      verticalPosition: 'bottom'
    });

    snackBarRef.onAction().subscribe(() => {
      this.router.navigate(['/login']);
    });
  }

  incrementViewCount(postId: number): void {
    this.postService.incrementViewCount(postId).subscribe({
      next: () => {
        // View count incremented successfully
      },
      error: (error) => {
        console.error('Error incrementing view count:', error);
      }
    });
  }

  goToUserProfile(userId: number, event?: Event): void {
  if (event) {
    event.stopPropagation();
  }
  this.router.navigate(['/user', userId]);
}
}

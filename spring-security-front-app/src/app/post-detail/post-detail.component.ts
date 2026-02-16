import { Component, OnInit, OnDestroy, ViewChild, ElementRef } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { PostService } from '../service/post.service';
import { AuthService } from '../service/auth.service';
import { Post } from '../model/post.model';
import { CommentService } from '../service/comment.service';
import { Comment } from '../model/comment.model';
import { FormControl, Validators } from '@angular/forms';
import { interval, Subscription } from 'rxjs';

type PlayerState = 'IDLE' | 'PROCESSING' | 'NOT_YET_AVAILABLE' | 'LIVE' | 'ENDED' | 'ERROR';

@Component({
  selector: 'app-post-detail',
  templateUrl: './post-detail.component.html',
  styleUrls: ['./post-detail.component.css']
})
export class PostDetailComponent implements OnInit, OnDestroy {
  @ViewChild('videoEl', { static: false }) videoEl?: ElementRef<HTMLVideoElement>;

  playerState: PlayerState = 'IDLE';
  scheduledAtText: string = '';

  private syncSub?: Subscription;
  private postId!: number;
  private latestOffsetSeconds = 0;

  // da ne cure blob URL-ovi
  private currentObjectUrl?: string;

  post: Post | null = null;
  isLoading = true;
  errorMessage: string | null = null;

  comments: Comment[] = [];
  commentsPage = 0;
  commentsSize = 5;
  hasMoreComments = true;
  isLikeLoading = false;

  commentControl = new FormControl('', [
    Validators.required,
    Validators.maxLength(1000)
  ]);

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private postService: PostService,
    private commentService: CommentService,
    private snackBar: MatSnackBar,
    public authService: AuthService
  ) {}

  ngOnInit(): void {
    this.postId = Number(this.route.snapshot.paramMap.get('id'));
    if (this.postId) {
      this.incrementViewCount(this.postId);
      this.loadPost(this.postId);
      this.loadComments(this.postId);
    }
  }

  ngOnDestroy(): void {
    this.destroyPlayer();
  }

  private destroyPlayer(): void {
    this.syncSub?.unsubscribe();
    this.syncSub = undefined;

    const video = this.videoEl?.nativeElement;
    if (video) {
      try { video.pause(); } catch {}
      video.removeAttribute('src');
      video.load();
      try { video.currentTime = 0; } catch {}
      video.controls = true;
    }

    if (this.currentObjectUrl) {
      URL.revokeObjectURL(this.currentObjectUrl);
      this.currentObjectUrl = undefined;
    }
  }

  loadPost(id: number): void {
    this.isLoading = true;
    this.errorMessage = null;

    this.postService.getPostById(id).subscribe({
      next: (post) => {
        this.post = post;
        this.isLoading = false;

        // umesto HLS: MP4 sync
        setTimeout(() => this.setupMp4AndSync(id));
      },
      error: (error) => {
        this.errorMessage = 'Failed to load post';
        this.isLoading = false;
        console.error('Error loading post:', error);
      }
    });
  }

  private lockPlayerEnded(): void {
    const video = this.videoEl?.nativeElement;
    if (!video) return;

    // stop sync + očisti
    this.destroyPlayer();

    try { video.pause(); } catch {}
    video.removeAttribute('src');
    video.load();
    video.controls = false;
  }

  /**
   * MP4 playback + watch-info sync
   * - koristi /api/posts/{id}/video (backend bira transcoded/original)
   * - po watch-info offsetSeconds radi seek/sync
   */
  private setupMp4AndSync(id: number): void {
    this.playerState = 'PROCESSING';

    this.postService.getWatchInfo(id).subscribe({
      next: (info) => {
        if (info.state === 'NOT_YET_AVAILABLE') {
          this.playerState = 'NOT_YET_AVAILABLE';
          this.scheduledAtText = info.scheduledAt ? this.formatDate(info.scheduledAt) : '';
          return;
        }

        if (info.state === 'ENDED') {
          this.playerState = 'ENDED';
          this.lockPlayerEnded();
          return;
        }

        // LIVE
        const video = this.videoEl?.nativeElement;
        if (!video) return;

        // uzmi početni offset
        this.latestOffsetSeconds = Number(info.offsetSeconds ?? 0);

        // učitaj MP4 blob (transcoded ako je DONE)
        this.postService.getVideo(id).subscribe({
          next: (blob) => {
            // očisti stari blob URL
            if (this.currentObjectUrl) {
              URL.revokeObjectURL(this.currentObjectUrl);
              this.currentObjectUrl = undefined;
            }

            this.currentObjectUrl = URL.createObjectURL(blob);
            video.src = this.currentObjectUrl;

            // kad metapodaci stignu, pomeri na offset
            const onLoadedMeta = () => {
              video.removeEventListener('loadedmetadata', onLoadedMeta);
              try { video.currentTime = this.latestOffsetSeconds; } catch {}
            };
            video.addEventListener('loadedmetadata', onLoadedMeta);

            this.playerState = 'LIVE';

            // start sync loop
            this.startSyncLoop(id);
          },
          error: (e) => {
            console.error('MP4 load error', e);
            this.playerState = 'ERROR';
          }
        });
      },
      error: (err) => {
        console.error('watch-info error', err);
        this.playerState = 'ERROR';
      }
    });
  }

  private startSyncLoop(id: number): void {
    const video = this.videoEl?.nativeElement;
    if (!video) return;

    this.syncSub?.unsubscribe();
    this.syncSub = interval(10000).subscribe(() => {
      this.postService.getWatchInfo(id).subscribe({
        next: (info) => {
          this.latestOffsetSeconds = Number(info.offsetSeconds ?? 0);

          if (info.state === 'NOT_YET_AVAILABLE') {
            this.playerState = 'NOT_YET_AVAILABLE';
            return;
          }

          if (info.state === 'ENDED') {
            this.playerState = 'ENDED';
            this.lockPlayerEnded();
            return;
          }

          // LIVE
          this.playerState = 'LIVE';

          // ako korisnik gleda (nije pauzirao), koriguj drift
          if (!video.paused) {
            const drift = video.currentTime - this.latestOffsetSeconds;
            if (Math.abs(drift) > 2) {
              try { video.currentTime = this.latestOffsetSeconds; } catch {}
            }
          }
        },
        error: (e) => console.error('sync watch-info error', e)
      });
    });
  }

  goBack(): void {
    this.router.navigate(['/']);
  }

  formatDate(dateValue: any): string {
    if (Array.isArray(dateValue)) {
      const [y, mo, d, h = 0, mi = 0, s = 0] = dateValue;
      const date = new Date(y, (mo ?? 1) - 1, d ?? 1, h, mi, s);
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
    this.commentService.getComments(postId, this.commentsPage, this.commentsSize).subscribe({
      next: (response) => {
        this.comments = response.content;
        this.hasMoreComments = !response.last;
      },
      error: (error) => {
        console.error('Error loading comments:', error);
      }
    });
  }

  loadMoreComments(): void {
    if (!this.post) return;

    this.commentsPage++;
    this.commentService.getComments(this.post.id, this.commentsPage, this.commentsSize).subscribe({
      next: (response) => {
        this.comments = [...this.comments, ...response.content];
        this.hasMoreComments = !response.last;
      },
      error: (error) => {
        console.error('Error loading more comments:', error);
      }
    });
  }

  addComment(): void {
    if (!this.authService.isLoggedIn()) {
      this.showLoginRequired('Login to leave comments on posts');
      return;
    }

    if (!this.post || this.commentControl.invalid) return;

    this.commentService.addComment(this.post.id, this.commentControl.value!).subscribe({
      next: () => {
        this.commentControl.reset();
        this.commentsPage = 0;
        this.loadComments(this.post!.id);
      },
      error: (err) => {
        console.error('Add comment failed:', err);
        if (err.status === 401 || err.status === 403) {
          this.showLoginRequired('Login to leave comments on posts');
        } else if (err.status === 429) {
          this.snackBar.open('You reached the limit for commenting', 'Close', {
            duration: 5000,
            horizontalPosition: 'center',
            verticalPosition: 'bottom',
          });
        } else {
          this.snackBar.open('Error while commenting', 'Close', {
            duration: 5000,
            horizontalPosition: 'center',
            verticalPosition: 'bottom',
          });
        }
      }
    });
  }

  toggleLike(): void {
    if (!this.authService.isLoggedIn()) {
      this.showLoginRequired('Login to like posts');
      return;
    }

    if (!this.post || this.isLikeLoading) return;

    const postId = this.post.id;
    this.isLikeLoading = true;

    if (this.post.likedByMe) {
      this.postService.unlikePost(postId).subscribe({
        next: () => {
          this.post!.likedByMe = false;
          this.post!.likeCount = Math.max(0, (this.post!.likeCount ?? 0) - 1);
          this.isLikeLoading = false;
        },
        error: (err) => {
          console.error('Unlike failed', err);
          this.isLikeLoading = false;
          if (err.status === 401 || err.status === 403) {
            this.showLoginRequired('Login to like posts.');
          }
        }
      });
    } else {
      this.postService.likePost(postId).subscribe({
        next: () => {
          this.post!.likedByMe = true;
          this.post!.likeCount = (this.post!.likeCount ?? 0) + 1;
          this.isLikeLoading = false;
        },
        error: (err) => {
          console.error('Like failed', err);
          this.isLikeLoading = false;
          if (err.status === 401 || err.status === 403) {
            this.showLoginRequired('Login to like posts');
          }
        }
      });
    }
  }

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
      next: () => {},
      error: (error) => {
        console.error('Error incrementing view count:', error);
      }
    });
  }

  goToUserProfile(userId: number, event?: Event): void {
    if (event) event.stopPropagation();
    this.router.navigate(['/user', userId]);
  }
}
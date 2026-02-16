import { Component, OnInit, OnDestroy, ViewChild, ElementRef } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { DomSanitizer, SafeUrl } from '@angular/platform-browser';
import { MatSnackBar } from '@angular/material/snack-bar';
import { PostService } from '../service/post.service';
import { AuthService } from '../service/auth.service';
import { Post } from '../model/post.model';
import { CommentService } from '../service/comment.service';
import { Comment } from '../model/comment.model';
import { FormControl, Validators } from '@angular/forms';
import Hls from 'hls.js';
import { interval, Subscription } from 'rxjs';

type PlayerState = 'IDLE' | 'PROCESSING' | 'NOT_YET_AVAILABLE' | 'LIVE' | 'ENDED' | 'ERROR' | 'REGULAR';

@Component({
  selector: 'app-post-detail',
  templateUrl: './post-detail.component.html',
  styleUrls: ['./post-detail.component.css']
})
export class PostDetailComponent implements OnInit, OnDestroy {
  @ViewChild('videoEl', { static: false }) videoEl?: ElementRef<HTMLVideoElement>;

  playerState: PlayerState = 'IDLE';
  scheduledAtText: string = '';

  private hls?: Hls;
  private syncSub?: Subscription;
  private postId!: number;
  private latestOffsetSeconds = 0;
  private playListenerAttached = false;
  private onPlayHandler?: () => void;
  private onSeekingHandler?: () => void;
  private onTimeUpdateHandler?: () => void;

 
  private readonly LIVE_BACK_TOLERANCE = 0.25;
  private readonly LIVE_FWD_TOLERANCE = 1.0; 

  post: Post | null = null;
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
    Validators.maxLength(1000)
  ]);

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private postService: PostService,
    private commentService: CommentService,
    private sanitizer: DomSanitizer,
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

private destroyPlayer() {
  // stop periodic sync
  this.syncSub?.unsubscribe();
  this.syncSub = undefined;

  // destroy HLS instance
  if (this.hls) {
    this.hls.destroy();
    this.hls = undefined;
  }

  const video = this.videoEl?.nativeElement;
  if (video) {
    
    if (this.onPlayHandler) {
      video.removeEventListener('play', this.onPlayHandler);
    }
    if (this.onSeekingHandler) {
      video.removeEventListener('seeking', this.onSeekingHandler);
    }
    if (this.onTimeUpdateHandler) {
      video.removeEventListener('timeupdate', this.onTimeUpdateHandler);
    }

    
    try { video.pause(); } catch {}
    video.removeAttribute('src');
    video.load();
    try { video.currentTime = 0; } catch {}

    
    video.controls = true;
  }

  this.onPlayHandler = undefined;
  this.onSeekingHandler = undefined;
  this.onTimeUpdateHandler = undefined;
  this.playListenerAttached = false;
}
loadPost(id: number): void {
  this.isLoading = true;
  this.errorMessage = null;

  // očisti prethodni player
  this.destroyPlayer();
  this.videoUrl = null;
  this.playerState = 'IDLE';
  this.scheduledAtText = '';

  this.postService.getPostById(id).subscribe({
    next: (post) => {
      this.post = post;
      this.isLoading = false;

      setTimeout(() => {
        if (this.post?.scheduledAt) {
          // scheduled -> HLS + sync (live)
          this.setupHlsAndSync(id);
        } else {
          // normal -> MP4
          this.playerState = 'LIVE';
          this.loadVideo(id);
        }
      }, 0);
    },
    error: (error) => {
      this.errorMessage = 'Failed to load post';
      this.isLoading = false;
      console.error('Error loading post:', error);
    }
  });
}

  /**
   * Za obične postove: učitaj video kao blob i postavi src direktno.
   * Nema HLS-a, nema sync-a, nema blokiranja.
   */
  private setupRegularVideo(id: number): void {
    this.playerState = 'REGULAR';

    this.postService.getVideo(id).subscribe({
      next: (blob) => {
        const video = this.videoEl?.nativeElement;
        if (!video) return;

        const objectURL = URL.createObjectURL(blob);
        video.src = objectURL;
        video.controls = true;
      },
      error: (error) => {
        console.error('Error loading video:', error);
        this.playerState = 'ERROR';
      }
    });
  }

  private lockPlayerEnded() {
    const video = this.videoEl?.nativeElement;
    if (!video) return;

    this.destroyPlayer();

    try { video.pause(); } catch {}
    video.removeAttribute('src');
    video.load();

    video.controls = false;
  }

  /**
   * Za zakazane postove: HLS + sinhronizacija + blokiranje kada se završi.
   */
private setupHlsAndSync(id: number) {
  this.playerState = 'PROCESSING';

  this.postService.getWatchInfo(id).subscribe({
    next: (info) => {
      // NOT_YET_AVAILABLE / ENDED / LIVE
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

      const video = this.videoEl?.nativeElement;
      if (!video) return;

      const hlsUrl = this.postService.getHlsMasterUrl(id);

      // uvek update latest offset
      this.latestOffsetSeconds = Number(info.offsetSeconds ?? 0);

      // ukloni stare listenere (da ne duplira)
      if (this.onPlayHandler) video.removeEventListener('play', this.onPlayHandler);
      if (this.onSeekingHandler) video.removeEventListener('seeking', this.onSeekingHandler);
      if (this.onTimeUpdateHandler) video.removeEventListener('timeupdate', this.onTimeUpdateHandler);

      // play handler: kad korisnik klikne play, “zakucaj” na trenutni offset
      this.onPlayHandler = () => {
        this.postService.getWatchInfo(id).subscribe({
          next: (info2) => {
            this.latestOffsetSeconds = Number(info2.offsetSeconds ?? 0);
            // ne dozvoli restart: uvek na live
            video.currentTime = this.latestOffsetSeconds;
          },
          error: () => {}
        });
      };
      video.addEventListener('play', this.onPlayHandler);
      this.playListenerAttached = true;

      // === ANTI-SEEK (scheduled live) ===
      this.onSeekingHandler = () => {
        // scheduled je live: nema nazad
        const live = this.latestOffsetSeconds;
        const minT = Math.max(0, live - this.LIVE_BACK_TOLERANCE);
        const maxT = live + this.LIVE_FWD_TOLERANCE;

        if (video.currentTime < minT || video.currentTime > maxT) {
          video.currentTime = live;
        }
      };
      video.addEventListener('seeking', this.onSeekingHandler);

      // dodatni clamp (keyboard/edge cases)
      this.onTimeUpdateHandler = () => {
        const live = this.latestOffsetSeconds;
        const minT = Math.max(0, live - this.LIVE_BACK_TOLERANCE);
        if (video.currentTime < minT) {
          video.currentTime = live;
        }
      };
      video.addEventListener('timeupdate', this.onTimeUpdateHandler);

      // inicijalno postavi na live
      try { video.currentTime = this.latestOffsetSeconds; } catch {}

      // HLS attach
      if (video.canPlayType('application/vnd.apple.mpegurl')) {
        video.src = hlsUrl;
        this.playerState = info.state; // LIVE
      } else if (Hls.isSupported()) {
        this.hls = new Hls({
          lowLatencyMode: true,
          backBufferLength: 30
        });

        this.hls.loadSource(hlsUrl);
        this.hls.attachMedia(video);

        this.hls.on(Hls.Events.MANIFEST_PARSED, () => {
          this.playerState = info.state; // LIVE
          // opet zakucaj na live nakon parsiranja
          try { video.currentTime = this.latestOffsetSeconds; } catch {}
        });

        this.hls.on(Hls.Events.ERROR, (_, data) => {
          if (data?.response?.code === 404) {
            this.playerState = 'PROCESSING';
            this.retryHlsLater(id);
          } else {
            console.error('HLS error', data);
            this.playerState = 'ERROR';
          }
        });
      } else {
        this.playerState = 'ERROR';
        console.error('HLS not supported in this browser');
        return;
      }

      // periodic sync
      this.startSyncLoop(id);
    },
    error: (err) => {
      console.error('watch-info error', err);
      this.playerState = 'ERROR';
    }
  });
}

  private retryHlsLater(id: number) {
    this.destroyPlayer();
    setTimeout(() => this.setupHlsAndSync(id), 2000);
  }

private startSyncLoop(id: number) {
  const video = this.videoEl?.nativeElement;
  if (!video) return;

  this.syncSub?.unsubscribe();
  this.syncSub = interval(3000).subscribe(() => { // češće od 10s radi stabilnije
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
        this.playerState = info.state;

        if (!video.paused) {
          const drift = video.currentTime - this.latestOffsetSeconds;

        
          if (drift < -2) {
            video.currentTime = this.latestOffsetSeconds;
          }

         
          if (drift > this.LIVE_FWD_TOLERANCE) {
            video.currentTime = this.latestOffsetSeconds;
          }

          // zabrani “nazad” i tokom playback-a
          const minT = Math.max(0, this.latestOffsetSeconds - this.LIVE_BACK_TOLERANCE);
          if (video.currentTime < minT) {
            video.currentTime = this.latestOffsetSeconds;
          }
        }
      },
      error: (e) => console.error('sync watch-info error', e)
    });
  });
}

 loadVideo(id: number): void {
  const video = this.videoEl?.nativeElement;
  if (!video) return;

  this.postService.getVideo(id).subscribe({
    next: (blob) => {
      const objectURL = URL.createObjectURL(blob);

      // postavi direktno na <video>
      video.src = objectURL;
      video.load();


      this.videoUrl = this.sanitizer.bypassSecurityTrustUrl(objectURL);
    },
    error: (error) => {
      console.error('Error loading video:', error);
      this.playerState = 'ERROR';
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
    this.commentService.getComments(postId, this.commentsPage, this.commentsSize)
      .subscribe({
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
    this.commentService.getComments(this.post.id, this.commentsPage, this.commentsSize)
      .subscribe({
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

    this.commentService.addComment(this.post.id, this.commentControl.value!)
      .subscribe({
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
            this.snackBar.open(
              'You reached the limit for commenting',
              'Close',
              { duration: 5000, horizontalPosition: 'center', verticalPosition: 'bottom' }
            );
          } else {
            this.snackBar.open(
              'Error while commenting',
              'Close',
              { duration: 5000, horizontalPosition: 'center', verticalPosition: 'bottom' }
            );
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
    if (event) {
      event.stopPropagation();
    }
    this.router.navigate(['/user', userId]);
  }
}
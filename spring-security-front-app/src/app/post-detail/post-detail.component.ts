import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { DomSanitizer, SafeUrl } from '@angular/platform-browser';
import { PostService } from '../service/post.service';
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

  post: Post | null = null;
  isLoading = true;
  errorMessage: string | null = null;
  videoUrl: SafeUrl | null = null;

  comments: Comment[] = [];
  commentsPage = 0;
  commentsSize = 5;
  hasMoreComments = true;

  commentControl = new FormControl('', [
    Validators.required,
    Validators.maxLength(1000)
  ]);


  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private postService: PostService,
    private commentService: CommentService,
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
        this.loadComments(id);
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

  loadComments(postId: number): void {
    this.commentService.getComments(postId, this.commentsPage, this.commentsSize)
      .subscribe(response => {
        this.comments = response.content;
        this.hasMoreComments = !response.last;
      });
  }

  loadMoreComments(): void {
    if (!this.post) return;

    this.commentsPage++;
    this.commentService.getComments(this.post.id, this.commentsPage, this.commentsSize)
      .subscribe(response => {
        this.comments = [...this.comments, ...response.content];
        this.hasMoreComments = !response.last;
      });
  }

  addComment(): void {
    if (!this.post || this.commentControl.invalid) return;

    this.commentService.addComment(this.post.id, this.commentControl.value!)
      .subscribe(() => {
        this.commentControl.reset();
        this.commentsPage = 0;
        this.loadComments(this.post!.id);
      });
  }
}


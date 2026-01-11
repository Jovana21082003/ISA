import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { DomSanitizer, SafeUrl } from '@angular/platform-browser';
import { PostService } from '../service/post.service';
import { UserService } from '../service/user.service';
import { Post } from '../model/post.model';

@Component({
  selector: 'app-user-profile',
  templateUrl:  './user-profile.component.html',
  styleUrls:  ['./user-profile.component.css']
})
export class UserProfileComponent implements OnInit {

  userId: number | null = null;
  user: any = null;
  posts: Post[] = [];
  isLoading = true;
  errorMessage: string | null = null;
  thumbnailUrls: Map<number, SafeUrl> = new Map();

  constructor(
    private route:  ActivatedRoute,
    private router:  Router,
    private postService: PostService,
    private userService: UserService,
    private sanitizer: DomSanitizer
  ) {}

  ngOnInit(): void {
    this.route. paramMap.subscribe(params => {
      const id = params. get('id');
      if (id) {
        this. userId = Number(id);
        this.loadUserProfile();
        this.loadUserPosts();
      }
    });
  }

  loadUserProfile(): void {
    if (! this.userId) return;

    console.log('Loading profile for userId:', this.userId);  // DEBUG

    this.userService.getPublicProfile(this.userId).subscribe({
      next: (user) => {
        console.log('User response:', user);  // DEBUG - vidi šta dolazi
        this. user = user;  // <-- ISPRAVI:  samo 'user', ne 'user.user'
      },
      error:  (error) => {
        console.error('Error loading user profile:', error);
        this.errorMessage = 'Unable to find user';
      }
    });
  }

  loadUserPosts(): void {
    if (!this.userId) return;

    this.isLoading = true;
    this.postService.getUserPosts(this.userId).subscribe({
      next: (posts) => {
        console. log('Posts response:', posts);  // DEBUG
        this.posts = posts;
        this.isLoading = false;
        this.loadThumbnails();
      },
      error: (error) => {
        console.error('Error loading user posts:', error);
        this.isLoading = false;
      }
    });
  }

  loadThumbnails(): void {
    this.posts.forEach(post => {
      this.postService. getThumbnail(post.id).subscribe({
        next:  (blob) => {
          const objectURL = URL.createObjectURL(blob);
          this.thumbnailUrls.set(post.id, this.sanitizer.bypassSecurityTrustUrl(objectURL));
        },
        error: (error) => {
          console.error('Error loading thumbnail:', error);
        }
      });
    });
  }

  getThumbnailUrl(postId: number): SafeUrl | undefined {
    return this.thumbnailUrls.get(postId);
  }

  viewPost(postId: number): void {
    this. router.navigate(['/post', postId]);
  }

  goBack(): void {
    this.router.navigate(['/']);
  }

  formatDate(dateValue: any): string {
    if (Array.isArray(dateValue)) {
      const [y, mo, d, h = 0, mi = 0, s = 0] = dateValue;
      const date = new Date(y, (mo ??  1) - 1, d ?? 1, h, mi, s);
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
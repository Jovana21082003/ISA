import { Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { WatchPartySocketService } from 'src/app/service/watch-party-socket.service';
import { WatchPartyService } from 'src/app/service/watch-party.service';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { ConfigService } from 'src/app/service/config.service';
import { PostService } from 'src/app/service/post.service';
import { Post } from 'src/app/model/post.model';

@Component({
  selector: 'app-watch-party-room',
  templateUrl: './watch-party-room.component.html',
  styleUrls: ['./watch-party-room.component.css']
})
export class WatchPartyRoomComponent implements OnInit, OnDestroy {
  roomId!: string;
  roomLink = '';

  ownerUsername?: string;
  myUsername?: string;
  isOwner = false;

  posts: Post[] = [];
  isLoading = false;
  errorMessage = '';

  constructor(
    private route: ActivatedRoute,
    private socket: WatchPartySocketService,
    private wpApi: WatchPartyService,
    private http: HttpClient,
    private config: ConfigService,
    private postService: PostService
  ) {}

  ngOnInit(): void {
    this.roomId = this.route.snapshot.paramMap.get('roomId')!;
    this.roomLink = `${window.location.origin}/watch-party/${this.roomId}`;

    this.socket.connect(this.roomId);

    this.wpApi.getRoom(this.roomId).subscribe(info => {
      this.ownerUsername = info.owner;
      this.computeIsOwner();
    });

    const token = localStorage.getItem('jwt');
    const headers = token ? new HttpHeaders({ Authorization: `Bearer ${token}` }) : undefined;

    this.http.get<any>(this.config.whoami_url, { headers }).subscribe({
      next: (me) => {
        this.myUsername = me?.username ?? me?.email ?? me?.name;
        this.computeIsOwner();
      },
      error: () => {}
    });

    this.loadPosts();
  }

  private computeIsOwner() {
    if (!this.ownerUsername || !this.myUsername) return;
    this.isOwner = this.ownerUsername === this.myUsername;
  }

  private loadPosts() {
  this.isLoading = true;
  this.errorMessage = '';

  this.postService.getAllPosts().subscribe({
    next: (posts) => {
      this.posts = posts || [];
      this.isLoading = false;
    },
    error: () => {
      this.errorMessage = 'Failed to load posts';
      this.isLoading = false;
    }
  });
  }

  play(postId: number) {
    this.socket.sendPlay(this.roomId, postId);
  }

  copyLink() {
    navigator.clipboard.writeText(this.roomLink);
  }

  ngOnDestroy(): void {
    this.socket.disconnect();
  }

  formatFileSize(bytes?: number): string {
    if (bytes == null) return '';
    const kb = 1024;
    const mb = kb * 1024;
    const gb = mb * 1024;

    if (bytes >= gb) return (bytes / gb).toFixed(2) + ' GB';
    if (bytes >= mb) return (bytes / mb).toFixed(2) + ' MB';
    if (bytes >= kb) return (bytes / kb).toFixed(2) + ' KB';
    return bytes + ' B';
  }

  formatDate(dateLike: any): string {
    if (!dateLike) return '';
    const d = new Date(dateLike);
    if (isNaN(d.getTime())) return String(dateLike);
    return d.toLocaleString();
  }

  getThumbnailUrl(postId: number): string {
    return `${this.config.getApiUrl()}/api/posts/${postId}/thumbnail`;
  }
}
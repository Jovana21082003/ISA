export interface Post {
  id: number;
  title: string;
  description: string;
  tags: string[];
  createdAt: string;
  location?: string;
  userId: number;
  username: string;
  videoSize: number;
  thumbnailSize: number;
  viewCount: number;
  likeCount: number;
  likedByMe: boolean;
  scheduled: boolean;    
  scheduledAt: any; 
}

export interface PostRequest {
  title: string;
  description: string;
  tags?: string[];
  location?: string;
}


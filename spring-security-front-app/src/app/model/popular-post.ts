import { Post } from './post.model';

export interface PopularPost {
  post: Post;
  score: number;
  rank: number;
}
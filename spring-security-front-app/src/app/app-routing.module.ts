import { NgModule } from '@angular/core';
import { authGuard } from './guard/auth.guard';
import { RouterModule, Routes } from '@angular/router';
import { HomeComponent } from './home/home.component';
import { LoginComponent } from './login/login.component';
import { SignUpComponent } from './sign-up/sign-up.component';
import { CreatePostComponent } from './create-post/create-post.component';
import { PostsListComponent } from './posts-list/posts-list.component';
import { PostDetailComponent } from './post-detail/post-detail.component';
import { UserProfileComponent } from './user-profile/user-profile.component';
import { WatchPartyRoomComponent } from './watch-party/watch-party-room.component';

const routes: Routes = [
  //javne rute
  {
    path: '',
    component: HomeComponent,
    pathMatch: 'full'
  },
  {
    path: 'login',
    component: LoginComponent,
  },
  {
    path: 'signup',
    component: SignUpComponent,
  },
   {
    path: 'user/:id',
    component: UserProfileComponent 
  },
  {
    path: 'post/:id',
    component: PostDetailComponent,
  },
  //rute koje su zasticene
  {
    path: 'create-post',
    component: CreatePostComponent,
    canActivate: [authGuard]
  },
  {
    path: 'posts',
    component: PostsListComponent,
     canActivate: [authGuard]
  },
  { path: 'watch-party/:roomId', 
    component: WatchPartyRoomComponent,
    //canActivate: [authGuard] 
     },

];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }

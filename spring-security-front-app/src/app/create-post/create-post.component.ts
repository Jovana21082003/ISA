import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { PostService } from '../service/post.service';
import { PostRequest } from '../model/post.model';

@Component({
  selector: 'app-create-post',
  templateUrl: './create-post.component.html',
  styleUrls: ['./create-post.component.css']
})
export class CreatePostComponent implements OnInit {

  postForm: FormGroup;
  thumbnailFile: File | null = null;
  videoFile: File | null = null;
  thumbnailPreview: string | null = null;
  videoName: string | null = null;
  isUploading = false;
  errorMessage: string | null = null;
  tags: string[] = [];
  currentTag = '';

  constructor(
    private formBuilder: FormBuilder,
    private postService: PostService,
    private router: Router
  ) {
    this.postForm = this.formBuilder.group({
      title: ['', [Validators.required, Validators.maxLength(255)]],
      description: ['', [Validators.maxLength(5000)]],
      location: [''],
      scheduledAt: ['']  
    });
  }

  ngOnInit(): void {
  }

  onThumbnailSelected(event: any): void {
    const file = event.target.files[0];
    if (file) {
      if (!file.type.startsWith('image/')) {
        this.errorMessage = 'Please select a valid image file';
        return;
      }

      this.thumbnailFile = file;

      const reader = new FileReader();
      reader.onload = (e: any) => {
        this.thumbnailPreview = e.target.result;
      };
      reader.readAsDataURL(file);
    }
  }

  onVideoSelected(event: any): void {
    const file = event.target.files[0];
    if (file) {
      if (file.type !== 'video/mp4') {
        this.errorMessage = 'Only MP4 video format is allowed';
        return;
      }

      const maxSize = 200 * 1024 * 1024;
      if (file.size > maxSize) {
        this.errorMessage = 'Video size must not exceed 200MB';
        return;
      }

      this.videoFile = file;
      this.videoName = file.name;
      this.errorMessage = null;
    }
  }

  addTag(): void {
    if (this.currentTag.trim() && !this.tags.includes(this.currentTag.trim())) {
      this.tags.push(this.currentTag.trim());
      this.currentTag = '';
    }
  }

  
  removeTag(tag: string): void {
    this.tags = this.tags.filter(t => t !== tag);
  }

  onSubmit(): void {
    if (this.postForm.invalid) {
      this.errorMessage = 'Please fill in all required fields';
      return;
    }

    if (!this.thumbnailFile) {
      this.errorMessage = 'Please select a thumbnail image';
      return;
    }

    if (!this.videoFile) {
      this.errorMessage = 'Please select a video file';
      return;
    }

    this.isUploading = true;
    this.errorMessage = null;

    const postRequest: PostRequest = {
      title: this.postForm.value.title,
      description: this.postForm.value.description,
      location: this.postForm.value.location || undefined,
      tags: this.tags.length > 0 ? this.tags : undefined
    };
    
    const scheduledAt = this.postForm.value.scheduledAt || undefined; 
    
    this.postService.createPost(postRequest, this.thumbnailFile, this.videoFile, scheduledAt)
      .subscribe({
        next: (response) => {
          this.isUploading = false;
          this.router.navigate(['/posts']);
        },
error: (err) => {
  this.isUploading = false;

  console.log('STATUS:', err.status);
  console.log('ERROR BODY:', err.error);
  console.log('MESSAGE:', err.message);

  this.errorMessage =
    err?.error?.message ||
    (typeof err?.error === 'string' ? err.error : null) ||
    `Failed to create post (${err.status}).`;
}

      });
  }

  cancel(): void {
    this.router.navigate(['/posts']);
  }
}


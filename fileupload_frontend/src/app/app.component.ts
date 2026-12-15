import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnDestroy, OnInit } from '@angular/core';
import { finalize } from 'rxjs/operators';
import { FileUploadService } from './file-upload.service';
import { UploadedFile } from './uploaded-file';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent implements OnInit, OnDestroy {
  pageTitle = 'File manager';
  pageDescription = 'Upload files, then download or delete them from the list.';
  uploadedFiles: UploadedFile[] = [];
  statusMessage = '';
  uploadsInProgress = 0;
  isLoadingFiles = true;
  isDragging = false;
  hasError = false;
  bannerImageUrl: string | null = null;

  constructor(private readonly fileUploadService: FileUploadService) {
    document.title = this.pageTitle;
  }

  ngOnInit(): void {
    this.fileUploadService.list().subscribe({
      next: files => {
        this.uploadedFiles = files;
        this.isLoadingFiles = false;
      },
      error: error => {
        this.isLoadingFiles = false;
        this.hasError = true;
        this.statusMessage = this.getRequestErrorMessage('load files', error);
      }
    });
  }

  get fileSummary(): string {
    if (this.uploadedFiles.length === 0) {
      return '';
    }

    const totalSize = this.uploadedFiles.reduce((total, file) => total + file.size, 0);
    const label = this.uploadedFiles.length === 1 ? 'file' : 'files';
    return `${this.uploadedFiles.length} ${label}, ${this.formatSize(totalSize)}`;
  }

  onTitleChange(title: string): void {
    this.pageTitle = title;
    document.title = title || 'File manager';
  }

  onTitleInput(event: Event): void {
    this.onTitleChange((event.target as HTMLInputElement).value);
  }

  onDescriptionInput(event: Event): void {
    this.pageDescription = (event.target as HTMLTextAreaElement).value;
  }

  onBannerImageSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const image = input.files && input.files.length > 0 ? input.files[0] : null;
    if (image) {
      this.setBannerImage(image);
    }
    input.value = '';
  }

  removeBannerImage(): void {
    if (this.bannerImageUrl) {
      URL.revokeObjectURL(this.bannerImageUrl);
      this.bannerImageUrl = null;
    }
  }

  onFileInputChange(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.uploadFiles(Array.from(input.files || []));
    input.value = '';
  }

  onDragOver(event: DragEvent): void {
    event.preventDefault();
    this.isDragging = true;
  }

  onDragLeave(event: DragEvent): void {
    event.preventDefault();
    this.isDragging = false;
  }

  onDrop(event: DragEvent): void {
    event.preventDefault();
    this.isDragging = false;
    this.uploadFiles(Array.from(event.dataTransfer?.files || []));
  }

  uploadFiles(files: File[]): void {
    files.forEach(file => {
      this.hasError = false;
      this.uploadsInProgress += 1;
      this.fileUploadService.upload(file)
        .pipe(finalize(() => this.uploadsInProgress -= 1))
        .subscribe({
          next: uploadedFile => {
            this.uploadedFiles = [uploadedFile, ...this.uploadedFiles];
            this.hasError = false;
            this.statusMessage = `Uploaded "${uploadedFile.filename}".`;
          },
          error: error => {
            this.hasError = true;
            this.statusMessage = this.getUploadErrorMessage(file, error);
          }
        });
    });
  }

  downloadFile(file: UploadedFile): void {
    this.fileUploadService.download(file.id).subscribe({
      next: contents => {
        const downloadUrl = URL.createObjectURL(contents);
        const link = document.createElement('a');
        link.href = downloadUrl;
        link.download = file.filename;
        document.body.appendChild(link);
        link.click();
        link.remove();
        window.setTimeout(() => URL.revokeObjectURL(downloadUrl), 1000);
        this.hasError = false;
        this.statusMessage = `Downloaded "${file.filename}".`;
      },
      error: error => {
        this.hasError = true;
        this.statusMessage = this.getRequestErrorMessage(`download "${file.filename}"`, error);
      }
    });
  }

  deleteFile(file: UploadedFile): void {
    if (!window.confirm(`Permanently delete "${file.filename}"?`)) {
      return;
    }

    this.fileUploadService.delete(file.id).subscribe({
      next: () => {
        this.uploadedFiles = this.uploadedFiles.filter(item => item.id !== file.id);
        this.hasError = false;
        this.statusMessage = `Deleted "${file.filename}".`;
      },
      error: error => {
        this.hasError = true;
        this.statusMessage = this.getRequestErrorMessage(`delete "${file.filename}"`, error);
      }
    });
  }

  formatSize(bytes: number): string {
    if (bytes < 1024) {
      return `${bytes} B`;
    }

    const units = ['KB', 'MB', 'GB', 'TB'];
    let unitIndex = -1;
    do {
      bytes /= 1024;
      unitIndex += 1;
    } while (bytes >= 1024 && unitIndex < units.length - 1);

    return `${bytes.toFixed(bytes < 10 ? 2 : 1)} ${units[unitIndex]}`;
  }

  ngOnDestroy(): void {
    this.removeBannerImage();
  }

  private setBannerImage(image: File): void {
    this.removeBannerImage();
    this.bannerImageUrl = URL.createObjectURL(image);
  }

  private getUploadErrorMessage(file: File, error: unknown): string {
    const responseMessage = this.getResponseMessage(error);
    if (responseMessage) {
      return `Could not upload "${file.name}": ${responseMessage}`;
    }

    if (error instanceof HttpErrorResponse) {
      if (error.status === 0) {
        return `Could not connect to the backend while uploading "${file.name}". Check that it is running and try again.`;
      }
      return `Upload failed for "${file.name}" (HTTP ${error.status}).`;
    }

    return `Upload failed for "${file.name}". Please try again.`;
  }

  private getRequestErrorMessage(action: string, error: unknown): string {
    const responseMessage = this.getResponseMessage(error);
    if (responseMessage) {
      return `Could not ${action}: ${responseMessage}`;
    }

    if (error instanceof HttpErrorResponse && error.status === 0) {
      return `Could not connect to the backend to ${action}. Check that it is running and try again.`;
    }
    if (error instanceof HttpErrorResponse) {
      return `Could not ${action} (HTTP ${error.status}).`;
    }
    return `Could not ${action}. Please try again.`;
  }

  private getResponseMessage(body: unknown): string | null {
    if (body instanceof HttpErrorResponse) {
      body = body.error;
    }
    if (typeof body !== 'object' || body === null || !('message' in body)) {
      return null;
    }

    const message = (body as { message?: unknown }).message;
    return typeof message === 'string' ? message : null;
  }
}

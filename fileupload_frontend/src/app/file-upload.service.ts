import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../environments/environment';
import { UploadedFile } from './uploaded-file';

@Injectable({
  providedIn: 'root'
})
export class FileUploadService {
  private readonly uploadUrl = `${environment.apiBaseUrl}/files`;

  constructor(private readonly http: HttpClient) { }

  upload(file: File): Observable<UploadedFile> {
    const formData = new FormData();
    formData.append('file', file, file.name);
    return this.http.post<UploadedFile>(this.uploadUrl, formData);
  }
}

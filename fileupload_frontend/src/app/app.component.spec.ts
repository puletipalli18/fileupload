import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { async, ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { AppComponent } from './app.component';
import { FileUploadService } from './file-upload.service';
import { UploadedFile } from './uploaded-file';

describe('AppComponent', () => {
  let fixture: ComponentFixture<AppComponent>;
  let component: AppComponent;
  let fileUploadService: jasmine.SpyObj<FileUploadService>;

  beforeEach(async(() => {
    fileUploadService = jasmine.createSpyObj<FileUploadService>(
      'FileUploadService', ['list', 'upload', 'download', 'delete']);
    fileUploadService.list.and.returnValue(of([]));

    TestBed.configureTestingModule({
      declarations: [AppComponent],
      imports: [CommonModule],
      providers: [{ provide: FileUploadService, useValue: fileUploadService }]
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AppComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create the app and render the file manager', () => {
    expect(component).toBeTruthy();
    expect(fixture.nativeElement.textContent).toContain('Uploaded files');
  });

  it('should display an uploaded file returned by the API', () => {
    const uploaded: UploadedFile = {
      id: 'bca7ab94-78e1-4ec9-b32e-b33143c6c72d',
      filename: 'report.pdf',
      contentType: 'application/pdf',
      size: 2048,
      uploadedAt: '2026-12-12T06:00:00Z'
    };
    fileUploadService.upload.and.returnValue(of(uploaded));

    component.uploadFiles([new File(['report'], 'report.pdf', { type: 'application/pdf' })]);
    fixture.detectChanges();

    expect(fileUploadService.upload).toHaveBeenCalled();
    expect(component.uploadedFiles).toEqual([uploaded]);
    expect(fixture.nativeElement.textContent).toContain('report.pdf');
    expect(component.fileSummary).toBe('1 file, 2.00 KB');
  });

  it('should show the backend error when an upload fails', () => {
    fileUploadService.upload.and.returnValue(throwError(
      new HttpErrorResponse({ status: 400, error: { message: 'A non-empty file is required' } })
    ));

    component.uploadFiles([new File([''], 'empty.txt')]);

    expect(component.hasError).toBe(true);
    expect(component.statusMessage).toContain('A non-empty file is required');
  });
});

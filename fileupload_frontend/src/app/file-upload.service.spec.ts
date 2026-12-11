import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { FileUploadService } from './file-upload.service';
import { UploadedFile } from './uploaded-file';

describe('FileUploadService', () => {
  let service: FileUploadService;
  let httpTestingController: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule]
    });
    service = TestBed.inject(FileUploadService);
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
  });

  it('posts the selected file as multipart form data to the upload endpoint', () => {
    const file = new File(['contents'], 'notes.txt', { type: 'text/plain' });
    const response: UploadedFile = {
      id: 'bca7ab94-78e1-4ec9-b32e-b33143c6c72d',
      filename: 'notes.txt',
      contentType: 'text/plain',
      size: 8
    };

    service.upload(file).subscribe(result => expect(result).toEqual(response));

    const request = httpTestingController.expectOne('/api/files');
    expect(request.request.method).toBe('POST');
    expect(request.request.body instanceof FormData).toBe(true);
    expect((request.request.body as FormData).get('file')).toEqual(file);
    request.flush(response);
  });
});

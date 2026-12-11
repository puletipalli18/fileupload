# File upload frontend

Angular file manager UI for the Spring Boot backend in `../fileupload_backend`.

## Run locally

1. Start the backend on `http://localhost:8080`.
2. From this directory, run `npm start`.
3. Open `http://localhost:4200`.

The Angular development server proxies `/api` requests to the backend. The current upload call sends each selected file as `multipart/form-data` to `POST /api/files` using the `file` field. The response is shown in the list for the current browser session. A list endpoint, download endpoint, and delete endpoint are not implemented yet.

The API base path is configured in `src/environments/environment.ts` and `src/environments/environment.prod.ts`. For production, route `/api` to the backend or change the production API base URL.

## Build and tests

- `npm run build` creates the production build in `dist/`.
- `npm test -- --watch=false --browsers=ChromeHeadless` runs unit tests.

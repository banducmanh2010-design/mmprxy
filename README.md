# MMPRXY — Local Profile Manager

A lightweight React + TypeScript workspace for organizing profile records and proxy endpoint metadata locally.

## Features
- Import and export profile lists as JSON or CSV.
- Search, filter, select, deduplicate by profile ID, and manage lifecycle states.
- Simulate round-robin/random-style profile selection without opening network connections.
- Mark profiles as Ready, In Use, Burned, or Expired; purge archived records.
- Browser localStorage persistence.

## Safety and privacy
- This project is a local data organizer, not a proxy client or browser-fingerprint spoofing tool.
- Rotation is a UI simulation only. It does not route traffic, change IP addresses, or test remote endpoints.
- Do not enter passwords, access tokens, or private proxy credentials. Import strips URL user-info and exports only endpoint metadata.
- The repository is currently public. Keep private data out of commits.

## Run locally
Requires Node.js 20+.

```bash
npm install
npm run dev
```

Create a production build:

```bash
npm run build
npm run preview
```

GitHub Actions builds on pushes and pull requests to `main`, then uploads the `dist/` artifact.

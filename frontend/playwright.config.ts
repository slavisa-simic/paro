import { defineConfig } from '@playwright/test'

const port = Number(process.env.PARO_WEB_PORT ?? 5173)
const baseURL = 'http://127.0.0.1:' + port

export default defineConfig({
  testDir: './tests',
  use: {
    baseURL,
    channel: process.platform === 'win32' ? 'msedge' : 'chromium',
  },
  webServer: {
    command: 'npm run dev -- --host 127.0.0.1 --port ' + port + ' --strictPort',
    url: baseURL,
    reuseExistingServer: !process.env.PARO_WEB_PORT,
  },
})

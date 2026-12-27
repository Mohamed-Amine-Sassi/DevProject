import type { NextConfig } from 'next';

/** Le navigateur appelle /api sur Next.js, qui relaie vers la gateway : pas de CORS à configurer. */
const gateway = process.env.GATEWAY_URL ?? 'http://localhost:8090';

const config: NextConfig = {
  rewrites: async () => [{ source: '/api/:path*', destination: `${gateway}/api/:path*` }],
};

export default config;

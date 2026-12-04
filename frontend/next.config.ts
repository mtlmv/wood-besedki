import type { NextConfig } from 'next';
import { networkInterfaces } from 'node:os';
let lanHosts: string[] = [];
try { lanHosts = Object.values(networkInterfaces()).flatMap(addresses => (addresses ?? []).filter(address => address.family === 'IPv4' && !address.internal).map(address => address.address)); } catch { /* Network interfaces may be hidden in a build sandbox. */ }
const config: NextConfig = { output: 'standalone', devIndicators: false, allowedDevOrigins: ['127.0.0.1', ...lanHosts] };
export default config;

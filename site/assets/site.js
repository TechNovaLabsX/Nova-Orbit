'use strict';
function verifiedRelease(manifest) {
  if (manifest?.schema !== 1 || manifest.status !== 'verified' || !manifest.artifact) return null;
  const { version, filename, url, sha256, bytes, androidTested, authorized } = manifest.artifact;
  if (androidTested !== true || authorized !== true || !Number.isSafeInteger(bytes) || bytes < 1 ||
      typeof version !== 'string' || !/^v?[0-9]+\.[0-9]+\.[0-9]+(?:-[A-Za-z0-9.-]+)?$/.test(version) ||
      typeof sha256 !== 'string' || !/^[a-f0-9]{64}$/.test(sha256) ||
      typeof filename !== 'string' || !/^Nova-Orbit-[A-Za-z0-9._-]+\.apk$/.test(filename) ||
      typeof url !== 'string') return null;
  let location;
  try { location = new URL(url); } catch { return null; }
  const releasePath = `/TechNovaLabsX/Nova-Orbit/releases/download/${version}/${filename}`;
  if (location.origin !== 'https://github.com' || location.pathname !== releasePath ||
      location.search || location.hash || location.username || location.password) return null;
  return { version, url, sha256 };
}

async function updateDownload() {
  const region = document.querySelector('#release-actions');
  if (!region) return;
  try {
    const response = await fetch('release.json', { cache: 'no-store', credentials: 'same-origin' });
    if (!response.ok) return;
    const release = verifiedRelease(await response.json());
    if (!release) return;
    const link = document.createElement('a');
    link.className = 'button primary';
    link.href = release.url;
    link.textContent = 'Download APK';
    region.querySelector('button').replaceWith(link);
    document.querySelector('#download-status').textContent = `Verified public release: ${release.version}.`;
    document.querySelector('#hero-release').textContent = `Public APK: ${release.version}`;
    const consoleRelease = document.querySelector('#console-release');
    consoleRelease.textContent = release.version;
    consoleRelease.className = 'pass';
    document.querySelector('#facts-release').textContent = release.version;
    const checksum = document.querySelector('#checksum');
    checksum.hidden = false;
    checksum.textContent = `SHA-256: ${release.sha256}`;
  } catch {
    // Keep the download unavailable if its public release data cannot be verified.
  }
}
updateDownload();

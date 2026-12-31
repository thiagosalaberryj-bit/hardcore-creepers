// Shields matches exact filenames, but each release has a versioned JAR.
const releases = 'https://api.github.com/repos/thiagosalaberryj-bit/hardcore-creepers/releases'

async function jarDownloads() {
  const signal = AbortSignal.timeout(7000)
  let total = 0
  for (let page = 1; ; page++) {
    const response = await fetch(`${releases}?per_page=100&page=${page}`, {
      headers: { 'User-Agent': 'hardcore-creepers-wiki' },
      signal
    })
    if (!response.ok) throw new Error(`GitHub releases: ${response.status}`)
    for (const release of await response.json()) {
      if (release.draft) continue
      for (const asset of release.assets) {
        if (/\.jar$/i.test(asset.name)) total += asset.download_count
      }
    }
    if (!response.headers.get('link')?.includes('rel="next"')) return total
  }
}

export default {
  async fetch() {
    const downloads = await jarDownloads()
    return Response.json({
      schemaVersion: 1, label: 'GitHub JAR', message: String(downloads), color: '007ec6'
    }, {
      headers: { 'Cache-Control': 'public, max-age=300, s-maxage=3600, stale-while-revalidate=86400' }
    })
  }
}

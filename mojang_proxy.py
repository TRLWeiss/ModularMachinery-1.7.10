#!/usr/bin/env python3
"""Simple HTTP proxy that redirects old Mojang S3 URLs to new API URLs."""
import http.server
import json
import urllib.request
import sys

class RedirectHandler(http.server.BaseHTTPRequestHandler):
    def do_GET(self):
        path = self.path
        if '/versions/' in path and path.endswith('.json'):
            # Version JSON request - redirect to piston-meta
            version = path.split('/')[-1].replace('.json', '')
            # We need to look up the version manifest first
            try:
                manifest_url = 'https://piston-meta.mojang.com/mc/game/version_manifest_v2.json'
                manifest = json.loads(urllib.request.urlopen(manifest_url).read())
                for v in manifest['versions']:
                    if v['id'] == version:
                        # Fetch the actual version JSON
                        version_json = urllib.request.urlopen(v['url']).read()
                        self.send_response(200)
                        self.send_header('Content-Type', 'application/json')
                        self.end_headers()
                        self.wfile.write(version_json)
                        return
                self.send_error(404)
            except Exception as e:
                self.send_error(500, str(e))
        elif '/versions/' in path and path.endswith('.jar'):
            # Client/Server JAR request
            version = path.split('/')[-1].replace('.jar', '').replace('minecraft_server.', '')
            try:
                manifest_url = 'https://piston-meta.mojang.com/mc/game/version_manifest_v2.json'
                manifest = json.loads(urllib.request.urlopen(manifest_url).read())
                for v in manifest['versions']:
                    if v['id'] == version:
                        version_data = json.loads(urllib.request.urlopen(v['url']).read())
                        if 'minecraft_server' in path:
                            jar_url = version_data['downloads']['server']['url']
                        else:
                            jar_url = version_data['downloads']['client']['url']
                        jar_data = urllib.request.urlopen(jar_url).read()
                        self.send_response(200)
                        self.send_header('Content-Type', 'application/octet-stream')
                        self.end_headers()
                        self.wfile.write(jar_data)
                        return
                self.send_error(404)
            except Exception as e:
                self.send_error(500, str(e))
        else:
            self.send_error(404)

    def log_message(self, format, *args):
        pass  # Suppress logging

if __name__ == '__main__':
    port = int(sys.argv[1]) if len(sys.argv) > 1 2>&1 || echo "Proxy setup not needed"

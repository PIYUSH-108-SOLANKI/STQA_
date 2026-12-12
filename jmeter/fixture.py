"""Tiny loopback-only HTTP fixture for validating the JMeter plans."""

import argparse
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import parse_qs, urlsplit


PAGES = {
    "/": '<h1>Home Page</h1><a href="/promotions/pants-all.html">Shop Pants</a>',
    "/promotions/pants-all.html": '<h1>Pants</h1><a class="product-item-link">Sample pants</a>',
    "/catalogsearch/result/": (
        "<h1>Search results for: Radiant Tee</h1>"
        '<a href="/radiant-tee.html">Radiant Tee</a>'
    ),
    "/radiant-tee.html": "<h1>Radiant Tee</h1><p>SKU: WS12</p>",
}


def serve(port, status, omit_markers):
    class FixtureHandler(BaseHTTPRequestHandler):
        def do_GET(self):
            request = urlsplit(self.path)
            content = PAGES.get(request.path)
            if request.path == "/catalogsearch/result/" and parse_qs(request.query).get("q") != ["Radiant Tee"]:
                content = None

            if content is None:
                self.send_error(404, "Unknown fixture request")
                return

            if omit_markers:
                content = "<h1>Intentional fixture assertion probe</h1>"
            body = f"<!doctype html><html><body>{content}</body></html>".encode("utf-8")
            self.send_response(status)
            self.send_header("Content-Type", "text/html; charset=utf-8")
            self.send_header("Content-Length", str(len(body)))
            self.end_headers()
            self.wfile.write(body)

    with ThreadingHTTPServer(("127.0.0.1", port), FixtureHandler) as server:
        print(f"Local STQA fixture listening on 127.0.0.1:{port}", flush=True)
        server.serve_forever()


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--port", type=int, default=8765)
    parser.add_argument("--status", type=int, choices=(200, 201), default=200, help="201 is for an assertion check")
    parser.add_argument("--omit-markers", action="store_true", help="Return deliberate wrong content for an assertion check")
    options = parser.parse_args()
    serve(options.port, options.status, options.omit_markers)

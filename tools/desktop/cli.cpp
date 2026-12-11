// Desktop test tool: runs the same conversion core as the Android app.
//   folio-cli input.djvu output.pdf [--no-text] [--components]
#include "converter.h"
#include <chrono>
#include <cstdio>
#include <cstring>
#include <string>

namespace {
struct Console : folio::Callbacks {
  bool quiet = false;
  bool progress(int, int, double) override { return true; }
  void log(const std::string &line) override {
    if (!quiet) fprintf(stderr, "%s\n", line.c_str());
  }
};
}  // namespace

int main(int argc, char **argv) {
  if (argc < 3 && !(argc == 3 && !strcmp(argv[2], "--components"))) {
    fprintf(stderr, "usage: %s input.djvu output.pdf [--no-text] [--quiet]\n       %s input.djvu --components\n",
            argv[0], argv[0]);
    return 2;
  }
  Console cb;
  try {
    if (!strcmp(argv[2], "--components")) {
      for (auto &n : folio::components(argv[1], cb)) printf("%s\n", n.c_str());
      return 0;
    }
    folio::Options o;
    o.input = argv[1];
    o.output = argv[2];
    o.title = "test";
    o.producer = "DJVU to PDF converter (desktop)";
    o.placeholder = "Seite %d konnte nicht gelesen werden (DjVu-Daten besch\xC3\xA4" "digt).";
    for (int i = 3; i < argc; ++i) {
      if (!strcmp(argv[i], "--no-text")) o.text = false;
      if (!strcmp(argv[i], "--quiet")) cb.quiet = true;
    }
    auto t0 = std::chrono::steady_clock::now();
    folio::Result r = folio::convert(o, cb);
    double s = std::chrono::duration<double>(std::chrono::steady_clock::now() - t0).count();
    printf("pages=%d damaged=%zu text=%d words=%d outline=%d bytes=%lld seconds=%.2f\n", r.pages, r.damaged.size(),
           r.textPages, r.words, r.outlineItems, (long long)r.bytes, s);
    if (!r.damaged.empty()) {
      printf("damaged:");
      for (int p : r.damaged) printf(" %d", p);
      printf("\n");
    }
    return 0;
  } catch (const std::exception &e) {
    fprintf(stderr, "ERROR %s\n", e.what());
    return 1;
  }
}

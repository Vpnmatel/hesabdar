import re, collections
lines = open("build.log", encoding="utf-8", errors="ignore").readlines()
errs = [l.rstrip() for l in lines if l.startswith("e: ")]
if not errs:
    print("".join(lines[-80:]))
else:
    print(f"=== ERRORS ({len(errs)}) ===")
    for e in errs:
        print(e)
    fmap = collections.defaultdict(set)
    for e in errs:
        m = re.match(r"e: file://([^:]+):(\d+):", e)
        if m:
            for k in range(max(1, int(m.group(2)) - 2), int(m.group(2)) + 3):
                fmap[m.group(1)].add(k)
    print("\n=== CONTEXT ===")
    for path, lns in sorted(fmap.items()):
        print("--- " + path.split("com/ashghar/accounting/")[-1] + " ---")
        try:
            src = open(path, encoding="utf-8", errors="ignore").readlines()
            for k in sorted(lns):
                if k <= len(src):
                    print(f"{k}: {src[k-1].rstrip()}")
        except Exception as ex:
            print(ex)

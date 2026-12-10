from collections import defaultdict
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import hashlib
import re
import sys

lib, artifact = map(Path, sys.argv[1:])
jars = sorted(lib.glob("*.jar"), key=lambda p: (not p.name.startswith("opencraft-"), p.name))
assert len(jars) > 1 and jars[0].name.startswith("opencraft-")
services = defaultdict(list)
written = {}
with ZipFile(artifact, "w", compression=ZIP_DEFLATED, compresslevel=6) as out:
    def write(name, content):
        out.writestr(name, content)
        written[name] = hashlib.sha256(content).digest()

    write("META-INF/MANIFEST.MF",
          b"Manifest-Version: 1.0\r\nMain-Class: kr.co.opencraft.OpenCraftApplication\r\n"
          b"Implementation-Version: 0.0.1\r\nMulti-Release: true\r\n\r\n")
    for jar in jars:
        with ZipFile(jar) as archive:
            for info in archive.infolist():
                name = info.filename
                if info.is_dir() or name in ("META-INF/MANIFEST.MF", "META-INF/INDEX.LIST"):
                    continue
                if re.fullmatch(r"META-INF/[^/]+\.(SF|RSA|DSA|EC)", name, re.I) or name.endswith("module-info.class"):
                    continue
                content = archive.read(info)
                if name.startswith("META-INF/services/"):
                    for line in content.decode("utf-8").splitlines():
                        provider = line.split("#", 1)[0].strip()
                        if provider and provider not in services[name]:
                            services[name].append(provider)
                    continue
                if re.match(r"^(?:META-INF/)?(?:LICENSE|NOTICE|COPYING|DEPENDENCIES|COPYRIGHT)(?:[._-].*)?$", name, re.I):
                    write(f"META-INF/bundled-notices/{jar.stem}/{name}", content)
                if name not in written:
                    write(name, content)
                elif written[name] != hashlib.sha256(content).digest():
                    print(f"Different duplicate retained from first archive: {name}")
    for name, providers in sorted(services.items()):
        write(name, ("\n".join(providers) + "\n").encode("utf-8"))

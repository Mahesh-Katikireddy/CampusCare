"""Produce a clean, runnable source archive without dependencies, build output, or secrets."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
root=Path(__file__).resolve().parents[1]
out=root/'public'/'CampusCare_Source.zip'
out.parent.mkdir(exist_ok=True)
excluded={'node_modules','target','dist','.git','.openai','__pycache__','.wrangler','outputs'}
with ZipFile(out,'w',ZIP_DEFLATED) as archive:
    for p in sorted(root.rglob('*')):
        if not p.is_file() or any(part in excluded for part in p.relative_to(root).parts):
            continue
        if p==out or p.name=='.env' or p.suffix=='.log':
            continue
        archive.write(p,Path('CampusCare')/p.relative_to(root))
print(out)

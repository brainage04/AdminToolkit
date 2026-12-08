# BrainageServerUtils icon

## The icon

`docs/icon/icon.png` is the current icon. Its SHA-256 is `1b3c0cb45d934645b3c2c8950068043788070763eb995c94f0379bc03f8ba382`.

## Making the icon

The icon is deterministic Pillow pixel art. Its regeneration reads only render.py and the textures in sources/ that it loads. The committed output scene or metadata is kept when the render writes one. Files for rejected candidates, earlier icons, capture harnesses, verification runs and duplicate round-3 copies were removed because this render does not read them.

## Regenerating

```sh
cd docs/icon/provenance && python3 render.py
```

Compare the regenerated pixels with the committed icon. Blender renders in this repository were run headless on CPU.

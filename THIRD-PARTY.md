# Third-party notices

This project is licensed under the ShoulderSurfing-ReachFixCompat License 1.1
(SSRFC-1.1) from 0.2.6 onward (see [LICENSE](LICENSE)), except
`EntityRayTrace.java`, which contains code ported from Reach Fix and remains
under the MIT License (Copyright (c) 2021 Meldexun).

This project compiles against two MIT-licensed mods. Neither jar is bundled
into the built artifact: they are declared as `compileOnly` in `build.gradle`,
so the output jar contains only this project's own classes.

**One file contains code ported from Reach Fix**, not merely API calls. See the
"Derived code" section below. Both licenses require the copyright notice and
permission notice to be included in all copies or substantial portions of the
software; the full MIT text of each project is reproduced at the end of this
document.

## Shoulder Surfing Reloaded

- Source: https://github.com/Exopandora/ShoulderSurfing
- License: MIT License (Copyright (c) Exopandora)
- File used: `libs/ShoulderSurfing-1.12.2-2.9.6.jar`
- Used for: `ShoulderHelper.shoulderSurfingLook`, `ShoulderHelper.ShoulderLook`,
  `ShoulderInstance.doShoulderSurfing` at compile time. API calls only; no code
  is copied from this project.

## Reach Fix

- Source: https://github.com/Meldexun/ReachFix
- License: MIT License (Copyright (c) 2021 Meldexun)
- File used: `libs/ReachFix-1.12.2-1.1.3.jar`
- Used for: the `@Mixin` target `EntityRendererHook#pointedObject`, plus
  `ReachFixUtil.getBlockReach` / `getEntityReach`, `BoundingBoxUtil`, and
  `ReachFixConfig.forceInteractionInsideVehicles`.

### Derived code

`src/main/java/com/bugedeyanzi/shoulderfix/EntityRayTrace.java` is a port of
`EntityRendererHook#getPointedEntity` from Reach Fix - a private method of
roughly 60 lines. It is private, so it can neither be injected nor called from
outside; the copy exists so that the ray origin and endpoint can be substituted.

Reproduced from the original: the entity selection predicate
(`EntitySelectors.NOT_SPECTATING`, `canBeCollidedWith`), the
`BoundingBoxUtil.getInteractionBoundingBox` lookup, the rider-interaction skip
combined with the `forceInteractionInsideVehicles` branch, the
`AABB.calculateIntercept` distance comparison, and the final
`RayTraceResult(entity, hitVec)` construction.

One deliberate difference: the "camera is inside the hitbox" test is evaluated
against the unmodified eye position rather than the offset ray origin. Using the
offset origin there would make the shoulder camera appear to stand inside nearby
entities and report them as pointed at even when the crosshair is elsewhere.

This constitutes a substantial portion of the original work. Attribution:
Copyright (c) 2021 Meldexun, MIT License. The full permission notice is
reproduced below.

## Runtime dependencies (not redistributed)

- Cleanroom Loader 0.7.14-alpha - LGPL-3.0
- Minecraft 1.12.2 / MinecraftForge - Mojang / Forge licenses
- Gradle 9.8.1 - Apache-2.0

## Licenses

### MIT License (Shoulder Surfing Reloaded)

```
MIT License

Copyright (c) Exopandora

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

### MIT License (Reach Fix)

```
MIT License

Copyright (c) 2021 Meldexun

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

# H01 / H04 geometry contract

Use finite double coordinates with positive x rightward and positive y upward in the Cartesian viewer. For center (x,y) and side L, the horizontal segment joins (x−L/2,y) and (x+L/2,y). Each vertical stroke spans y−L/2 to y+L/2 at one endpoint. Reject nonpositive sides, overflow and endpoint collapse at machine precision.

For center (0,0), L=100, depth 2, the children are at (−50,−50), (−50,50), (50,−50), (50,50) in generator order. Each length is 100/√2 per [requirements](REQUIREMENTS.md). Five shapes give fifteen segments. The earlier half-length prototype is incompatible.

Drawing.generate and HTreeGenerator.generate accept zero for an empty tree. The R03 object-list API accepts nonempty depths 1–7. The streaming visitor and R05 UI support 0–10. Geometry validates every center and endpoint before a shape can be returned.

The legacy TreeCanvas.display and SvgRenderer.render share the original downward-Y Viewport.fit. The Cartesian viewer and its file exports share Camera. Normalize the bounding box by its maximum extent, choose the smaller of the two padded scales and translate the midpoint to the viewport center. An empty set draws no lines. A too-small canvas is cleared until it has room. Reject nonrepresentable total extent.

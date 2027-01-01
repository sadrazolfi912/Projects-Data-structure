# H01 / H04 geometry contract

Use finite double coordinates with positive x rightward and positive y downward. For center (x,y) and side L, the horizontal segment joins (x−L/2,y) and (x+L/2,y). Each vertical stroke spans y−L/2 to y+L/2 at one endpoint. Reject nonpositive sides, overflow and endpoint collapse at machine precision.

For center (0,0), L=100, depth 2, the children are at (−50,−50), (−50,50), (50,−50), (50,50) in generator order. Each length is 100/√2 per [requirements](REQUIREMENTS.md). Five shapes give fifteen segments. The earlier half-length prototype is incompatible.

Drawing.generate accepts zero as an empty drawing. Interactive input and the existing public generator keep depths 1–7. This boundary interpretation reconciles two statements in the team spec pending confirmation. The adapter checks center, endpoints and generated descendants before calling the consumer. Direct HTreeGenerator callers still need the H02/H03 numeric policy.

TreeCanvas and SvgRenderer share Viewport.fit. Normalize the bounding box by its maximum extent, choose the smaller of the two padded scales and translate the midpoint to the viewport center. An empty set draws no lines. A too-small canvas is cleared until it has room. Reject nonrepresentable total extent.

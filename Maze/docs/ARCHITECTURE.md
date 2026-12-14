# Architecture

JavaFX entry points → controller → service/game → domain model + algorithms/generators + custom data structures. Rendering is a separate view concern. `model`, `algorithm`, `generator`, `datastructure` must remain free of JavaFX. The starter deliberately uses a single Maven module, classpath, FXML and CSS. Avoid circular package dependencies. Long-running search should run outside the FX application thread; animation should consume recorded events on the FX thread. Do not block FX with sleep.

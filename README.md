# JavaFX SVG Parser

[![Maven Central](https://img.shields.io/maven-central/v/ch.braincell/javafx-svg)](https://repo1.maven.org/maven2/ch/braincell/javafx-svg/)

A robust, modular SVG parser and renderer for JavaFX. This library converts SVG files directly into JavaFX Scene Graph nodes, providing high-fidelity vector graphics with support for gradients, filters, and full interactivity.

## 🚀 Key Features

* **Native JavaFX Integration**: Converts SVG elements (Path, Circle, Rectangle, Text, etc.) directly into JavaFX `Node` objects.
* **Advanced Styling**: Presentation attributes, inline `style="..."`, internal `<style>` rules, `display:none` and inherited `visibility`, plus stroke dash patterns and offsets.
* **Filter & Effect Support**: Resolves inline `filter="url(#...)"` references and maps supported SVG filter primitives to JavaFX effects through a dedicated `SVGFilterBuilder` and `EffectHandler`.
* **Reusable `<defs>` and `<use>` Content**: Instantiates referenced elements with inherited and presentation attributes, including gradients, `currentColor`, filters and `display:none`. Supports modern `href` and legacy `xlink:href` for image sources and gradient stop inheritance.
* **Forward and Fallback Paint Resolution**: Resolves linear/radial gradients declared before or after their references, including stroke and style usage, fallback colours and `none`.
* **Markers**: `marker-start`, `marker-mid` and `marker-end` on lines, polylines, polygons and paths, with `orient="auto"`, `refX`/`refY`, `viewBox` and stroke-relative sizing — so arrowheads on diagrams render as intended.
* **Advanced Text Runs**: Supports `<text>` and nested `<tspan>` content with per-run styling, flowing or absolute positioning, relative offsets and text anchoring.
* **Nested Filters and Clipping**: Applies filters and `clip-path` references to groups and text elements as well as primitive shapes.
* **Interactivity**: Built-in support for attaching event handlers to SVG elements via `MouseEventHandler`, allowing for clickable and interactive vector assets.
* **Zoomable Components**: Includes a `ZoomableScrollPane` for easy navigation of large or detailed vector graphics.
* **Conformant Viewports**: Both the outermost and any nested `<svg>` clip their content to their viewport, as SVG 1.1 requires, with full `viewBox` and `preserveAspectRatio` support.
* **Parser Safety and Isolation**: Rejects DTD/external entity declarations, restricts `<image>` sources to safe protocols and keeps styles and paint servers scoped to each parsed document.

## ⚠️ Current Limitations

As this is a lightweight parser designed for performance and JavaFX native compatibility, some advanced SVG features are not yet supported:

* **Animations:** SMIL (`<animate>`) and Scripting (`<script>`) are not supported.
* **Complex Filters:** While basic filters work, multi-stage or custom SVG filters may not render identical to a browser.
* **External CSS:** Styling is limited to presentation attributes, inline `style` and internal `<style>` blocks. Within a `<style>` block only simple selectors are honoured — a type or `*`, optionally combined with `.class` and `#id` (for example `rect.hot`), plus comma-separated selector lists. Combinators (`g > rect`), attribute selectors, pseudo-classes and at-rules such as `@media` are ignored. A `<style>` block only affects elements that follow it in document order.
* **Advanced Text:** `<tspan>` is supported, including per-run styling, absolute (`x`/`y`) and relative (`dx`/`dy`) positioning, `text-anchor` (applied per text chunk), `dominant-baseline` and `baseline-shift`. Because JavaFX `Text` is a leaf node, a `<text>` element becomes a `Group` holding one `Text` node per run. Not implemented: `textPath`, per-glyph rotation, and SVG glyph handling. Inside `<defs>` a `<text>` is flattened into a single run, so the styling and positioning of its `<tspan>` children are lost.
* **Image Aspect Ratio and Sources:** `<image>` supports `meet` (including JavaFX's default centred placement) and `none`; `slice` and the alignment keywords are ignored. For security, image URLs are limited to `http://`, `https://` and `data:` sources. Relative paths, `file:` URLs and other protocols such as `ftp:` are rejected.
* **Markers:** a `<marker>` has to be declared inside `<defs>`, and markers are only placed on `<line>`, `<polyline>`, `<polygon>` and `<path>` elements that are drawn directly (not on shapes reached through `<use>`). The marker viewport is not clipped, so content larger than `markerWidth`/`markerHeight` stays visible instead of being cut off.
* **Patterns and Masks:** `<pattern>` and `<mask>` are not implemented. A shape whose `fill` or `stroke` references a `<pattern>` is painted transparent unless the reference supplies a fallback colour, as in `fill="url(#pat) grey"`. Content inside a `<mask>` is ignored, so the masked element is drawn unmasked.
* **Clipping and Nested Viewports:** A JavaFX node can carry only one clip. If an `<svg>` viewport already has a clip and also declares `clip-path`, the `clip-path` is ignored so the viewport clip takes precedence.
* **Percentage Lengths:** a length given as a percentage is read as its bare number, because resolving it needs a viewport this parser does not track. The exception is `width`/`height` on an `<svg>`, where a percentage is treated as unspecified and the `viewBox` supplies the viewport instead. Font-relative units (`em`, `ex`) are likewise read as their bare number.
* **Large Files:** Very large SVGs with tens of thousands of paths may impact the JavaFX UI thread during the initial parsing phase.

## 📦 Installation

The library is published on [Maven Central](https://repo1.maven.org/maven2/ch/braincell/javafx-svg/).

Add the following dependency to your `pom.xml`:

```xml
<dependency>
    <groupId>ch.braincell</groupId>
    <artifactId>javafx-svg</artifactId>
    <version>1.0.1</version>
</dependency>
```

For Modular Projects, add this to your ```module-info.java```:

```Java
requires ch.braincell.javafx.svg;
```

## 🛠 Usage

### Loading an SVG

```SVGParser``` parses an SVG **string** and exposes the result as a JavaFX ```Group```:

```Java
import ch.braincell.javafx.svg.SVGParser;
import javafx.scene.Group;

String svg = new String(getClass().getResourceAsStream("/path/to/vector.svg").readAllBytes(),
        StandardCharsets.UTF_8);

SVGParser parser = new SVGParser();
parser.parse(svg);
Group svgNode = parser.getRoot();
```

A parser instance can be reused; each ```parse``` call replaces the previous result.

To react to mouse events on the generated nodes, pass a handler to ```parse```:

```Java
parser.parse(svg, event -> System.out.println(SVGParser.getSvgId((Node) event.getTarget())));
```

### Displaying in a Zoomable Pane

To take advantage of the built-in zoom functionality:

```Java
import ch.braincell.javafx.ZoomableScrollPane;

ZoomableScrollPane scrollPane = new ZoomableScrollPane(svgNode);
scene.setRoot(scrollPane);
```

## 📂 Project Architecture

The library is organized into specialized packages for a clean separation of concerns:

| Package                                 | Responsibility                                       |
| :---                                    | :---                                                 |
| ```ch.braincell.javafx.svg.element```   | SVG primitives (Path, Circle, Rectangle, Text, etc.) |
| ```ch.braincell.javafx.svg.attribute``` | Typed attribute conversion (lengths, colours, paint) |
| ```ch.braincell.javafx.svg.paint```     | Gradient management and Paint server handling        |
| ```ch.braincell.javafx.svg.filter```    | Implementation of SVG filter primitives and effects  |
| ```ch.braincell.javafx.svg.loader```    | Core parsing logic, Stylesheet handling, and IO      |
| ```ch.braincell.javafx.svg.define```    | Handles `<defs>` and reusable SVG assets             |

## ⚙️ Requirements

* Java: 21 or higher
* JavaFX: 21 or higher

## 📄 License

This project is open source. (Refer to your LICENSE file for details).

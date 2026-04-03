# JavaFX SVG Parser

A robust, modular SVG parser and renderer for JavaFX. This library converts SVG files directly into JavaFX Scene Graph nodes, providing high-fidelity vector graphics with support for gradients, filters, and interactivity.

# JavaFX SVG Parser

A robust, modular SVG parser and renderer for JavaFX. This library converts SVG files directly into JavaFX Scene Graph nodes, providing high-fidelity vector graphics with support for gradients, filters, and full interactivity.

## 🚀 Key Features

* [cite_start]**Native JavaFX Integration**: Converts SVG elements (Path, Circle, Rectangle, Text, etc.) directly into JavaFX `Node` objects.
* [cite_start]**Advanced Styling**: Supports CSS styling and a managed `SVGStyleStack` for dynamic look-and-feel[cite: 5, 6].
* [cite_start]**Filter & Effect Support**: Handles complex SVG effects through a dedicated `SVGFilterBuilder` and `EffectHandler`.
* [cite_start]**Interactivity**: Built-in support for attaching event handlers to SVG elements via `MouseEventHandler`, allowing for clickable and interactive vector assets.
* [cite_start]**Zoomable Components**: Includes a `ZoomableScrollPane` for easy navigation of large or detailed vector graphics.

## ⚠️ Current Limitations
As this is a lightweight parser designed for performance and JavaFX native compatibility, some advanced SVG features are not yet supported:
* **Animations:** SMIL (`<animate>`) and Scripting (`<script>`) are not supported.
* **Complex Filters:** While basic filters work, multi-stage or custom SVG filters may not render identical to a browser.
* **External CSS:** Styling is currently limited to inline attributes and internal `<style>` blocks.
* **Advanced Text:** Features like `textPath` or specific SVG glyph handling are not implemented.
* **Large Files:** Very large SVGs with tens of thousands of paths may impact the JavaFX UI thread during the initial parsing phase.

## 📦 Installation
Add the following dependency to your `pom.xml`:
```xml
<dependency>
    <groupId>ch.braincell</groupId>
    <artifactId>javafx.svg</artifactId>
    <version>0.9.2</version>
</dependency>
```
For Modular Projects, add this to your ```module-info.java```:
```Java
requires ch.braincell.javafx.svg;
```

## 🛠 Usage
### Loading an SVG
Use the ```SVGLoader``` to parse an SVG file into a JavaFX Group:
Java
```Java
import ch.braincell.javafx.svg.SVGParser;
import javafx.scene.Group;

// Initialize the parser and load your SVG
SVGParser parser = new SVGParser();
Group svgNode = parser.load(getClass().getResource("/path/to/vector.svg"));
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
| Package                              | Responsibility                                       |
| :---                                 | :---                                                 |
| ```ch.braincell.javafx.svg.elem```   | SVG primitives (Path, Circle, Rectangle, Text, etc.) |
| ```ch.braincell.javafx.svg.paint```  | Gradient management and Paint server handling        |
| ```ch.braincell.javafx.svg.filter``` | Implementation of SVG filter primitives and effects  |
| ```ch.braincell.javafx.svg.loader``` | Core parsing logic, Stylesheet handling, and IO      |
| ```ch.braincell.javafx.svg.define``` | Handles <defs> and reusable SVG assets               |

## ⚙️ Requirements
- Java: 21 or higher 
- JavaFX: 21 or higher 

## 📄 License

This project is open source. (Refer to your LICENSE file for details).

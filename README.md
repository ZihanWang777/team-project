# TikZ-Maker

TikZ-Maker is a Java Swing desktop application for creating mathematical and geometric diagrams and exporting them as LaTeX/TikZ. Create lines, polygons, ellipses, and function plots through a form, then export the whole diagram as a standalone `.tex` file, copy its TikZ code, or render it to PNG.

![TikZ-Maker sign-in screen](docs/images/sign-in.png)

## Team and user stories

| Use case | User story | MVP ownership |
| --- | --- | --- |
| 1. Create diagram elements | As a user, I want to enter the geometry and style of a shape so I can add it to my diagram. | Arad Fathalian and Zihan Wang (Use Cases 1–2) |
| 2. Update TikZ and preview | As a user, I want changes to update the TikZ output and preview so I can inspect the result. | Arad Fathalian and Zihan Wang (Use Cases 1–2) |
| 3. Edit or delete elements | As a user, I want to change or remove an existing shape so I can revise my diagram. | Helia Javidrad |
| 4. Save the diagram | As a user, I want to save a standalone `.tex` file or PNG, or copy TikZ into another document. | Jiayi Sun |

## Use cases

### 1. Create diagram elements

Sign in, select **Create Shape**, and choose **Line**, **Straight** (polygon), **Curve** (ellipse), or **Function**. Enter the shape's geometry and optional styling, then select **Create**. Valid input adds the shape to the current user's in-memory diagram. Invalid input leaves the dialog open for correction. Cancelling leaves the diagram unchanged.

### 2. Update TikZ and preview

TikZ is regenerated from the current diagram when exporting. **Save Preview (PNG)** compiles the diagram with `pdflatex` and renders the resulting PDF to an image. Automatic refresh of the editor's on-screen preview is pending.

### 3. Edit or delete elements

The edit and delete use case can update the stored shape list. The editor's shape cards still need to be connected to that list before these actions are available from the main window.

### 4. Save the diagram

After adding at least one shape, use the controls at the bottom of the editor.

- **Save Diagram** or **Ctrl+S** saves the entire diagram as a standalone `.tex` document.
- **Copy TikZ Code** copies the `tikzpicture` block for insertion into a LaTeX document that loads TikZ.
- **Save Preview (PNG)** renders the full diagram to a PNG file. It requires a working local LaTeX installation.
- Saving over an existing file asks for confirmation. Cancelling the dialog leaves the destination unchanged.

You can upload the exported `.tex` file to Overleaf manually. Direct Overleaf project integration is pending.

## How to run

1. Open the project folder in **IntelliJ IDEA** and import `pom.xml` as a Maven project.
2. Set the project and Maven runner to **JDK 17 or newer**. The Maven compiler is configured to target Java 16.
3. Run the `main` method in [Main.java](src/main/java/app/Main.java) with the project root as the working directory.
4. Create an account, sign in, and use **Create Shape** in the editor. Use **Change Password** or **Log Out** from the editor toolbar.

For PNG export, install a LaTeX distribution that provides `pdflatex`, `standalone`, TikZ/PGF, and PGFPlots. Confirm `pdflatex --version` works in the environment used to launch IntelliJ. TikZ copy and `.tex` export work without a local LaTeX installation.

## Libraries and tools

| Library or tool | Role | Documentation |
| --- | --- | --- |
| Java Swing | Desktop views, forms, clipboard, and file picker | [Swing](https://docs.oracle.com/javase/tutorial/uiswing/) |
| LaTeX and TikZ/PGF | Diagram source and local PDF compilation | [TikZ/PGF](https://www.ctan.org/pkg/pgf) |
| Apache PDFBox | Renders the compiled PDF to a PNG | [PDFBox](https://pdfbox.apache.org/) |
| JUnit 5 and Maven | Unit and integration tests, dependency management, and build | [Project dependencies](pom.xml) |

## Architecture

`AppBuilder` wires the Swing views, controllers, interactors, presenters, view models, and data access implementations. Controllers pass user input to the interactors. Presenters publish results through view models, and data access classes handle local accounts, file export, and rendering.

```mermaid
sequenceDiagram
    actor User
    participant Editor as Swing editor
    participant Translate as LaTeX interactor
    participant Store as User data access
    participant Save as Save controller and interactor
    participant File as Local file gateway

    User->>Editor: Create Shape
    Editor->>Translate: Submit shape input through controller
    Translate->>Store: Add shape to the current user's diagram
    Translate-->>Editor: Publish translation result through view model
    User->>Editor: Save Diagram and choose a destination
    Editor->>Store: Read the current user's shapes
    Editor->>Save: Export assembled TikZ as a standalone document
    Save->>File: Write the .tex file
```

## Running tests

From the project root, run:

```bash
mvn -Djava.awt.headless=true test
```

The suite covers account use cases, TikZ assembly, the save view's model updates, and translation-to-file integration. Manual PNG export requires the LaTeX tools listed above.

## Local data

Accounts are stored in the local `users.csv` file. Diagrams are held in memory during the application run. Export a diagram before closing the application if you want to keep its output.

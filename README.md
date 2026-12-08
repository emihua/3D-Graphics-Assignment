# 3D-Graphics-Assignment
Using OpenGL to render a museum scene. A 3rd year programming assignment.

## How to run
From a terminal (assuming JOGL environment already set up):
```
cd src
javac Robbie.java
java Robbie
```

Otherwise try
```
cd src
jc Robbie.java
j Robbie
```

Or if not on classpath (adjust to your path):
```
javac -cp c:/jogl26/jogamp-fat.jar;. Robbie.java
java --add-exports java.base/java.lang=ALL-UNNAMED --add-exports java.desktop/sun.java2d=ALL-UNNAMED --add-exports java.desktop/sun.awt=ALL-UNNAMED -cp c:/jogl26/jogamp-fat.jar;. Robbie
```
If successfully loaded, it should look like this: 
![screenshot](emilyhuang_screenshot.png)


The main class is `Robbie.java`

## User Interface
Every robot and lighting control is available both as a button in the panel at the bottom of the window and as a keyboard key.

### Movement
| Key   | Action                   |
|-------|--------------------------|
| W / S | Move forward / back      |
| A / D | Move left / right        |
| Q / E | Move up / down           |
| Left click + drag  | Move camera |

### Lighting
| Key | Action                  |
|-----|-------------------------|
| G   | World light on / off    |
| L   | Spotlight on / off      |
| K   | Dim the spotlight       |

### Robot controls
| Key | Action                  |
|-----|-------------------------|
| O   | Start the animation     |
| P   | Pause / resume          |
| R   | Reset                   |


## Textures
All textures used in this project have been digitally drawn by myself using Procreate.

## Code
Code supplied by tutorial materials has been clearly labelled. 

# Fourier Epicycle Engine
*A Java Swing engine for drawing complex shapes using Fourier series*

## Overview
This project visualizes how **Fourier series** can reconstruct complex shapes using rotating vectors (epicycles).  
A shape (such as heart, clover, Tux), or any closed curve, is sampled, converted into complex numbers, decomposed into Fourier coefficients, and then animated as a chain of rotating vectors.

The result is a smooth, intuitive demonstration of how Fourier series "draw" curves.

---

## ✨ Features

- Real‑time epicycle animation in Java Swing
- Python pipeline for generating Fourier coefficients
- Clean JSON format for shape data
- Normalization for consistent scaling
- Modular design - easy to plug in new shapes
- Pause/resume animation
- Supports any closed curve (parametric, spline, control points)

---

## 📐 How Fourier Series Reconstruct Shapes

Any closed 2D curve can be represented as a sequence of complex samples:

```text
z[k] = x[k] + i·y[k]
```
where z[k] is one sample point one the shape

If the curve is sampled uniformly, the Discrete Fourier Transform (DFT) gives coefficients:
```text
Cₙ = (1/N) Σ z[k] · e^(−i·2π·n·k/N)
```
We multiply each sample 𝑧[𝑘] by this rotating phasor and sum them all.

Intuition:

If the shape has a strong component that "vibrates" at frequency 𝑛, then when you multiply by the phasor 
and sum, the contributions line up and reinforce. 
If the shape doesn't match that frequency, the contributions cancel out.
This is essentially like centrifuging the unwanted frequencies.

Each coefficient (Cₙ) corresponds to:
- A frequency (how fast the vector rotates)
- A magnitude (length of the vector)
- A phase (initial angle)

The reconstruction is:
```text
z(t) = Σ Cₙ · e^(i 2π n t)
```
This is literally the head-to-tail rule - sum of all rotating vectos
Before, we had:

- 𝑧[𝑘]: discrete samples of the shape
- 𝐶𝑛: how much of each frequency is present

Now we want to draw the shape back using only the 𝐶𝑛.

## Project Architecture

### Python: Shape → Fourier Coefficients 

The Python script:
- Defines a shape (heart, clover, Tux, etc.)
- Normalizes it (centered, scaled)
- Computes Fourier coefficients
- Writes them to a JSON file

Key functions:
- normalize(z) — centers and scales the curve
- fourier_coeffs(z, n_terms) — computes DFT coefficients
- write_json(name, coeffs) — exports to JSON

This keeps the Java side clean and focused on visualization

### JSON Format
The json file contains a list of coefficients as shown
```text
[
  { "n": 0,  "re": 10.0, "im": 0.0 },
  { "n": 1,  "re": 5.0,  "im": -3.0 },
  { "n": -1, "re": 5.0,  "im": 3.0 },
  { "n": 2,  "re": 2.0,  "im": -1.0 }
]
```
Each coefficient has:
- n: (angular) frequency  
- re: real part of a complex number
- im: imaginary part of a complex number

### Java Swing: Epicycle Engine

The Java application:

- Loads the JSON
- Builds a list of rotating vectors
- Animates them at 60 FPS
- Draws the traced curve in real time

Core components:
- FourierApplication - the main class that uses the FourierCoefficientLoader and launches the Swing UI
- FourierCoefficientLoader - loads the coefficients from the json file into memory
- FourierVectorBuilder - transforms the coefficients into a list of vectors (List<Vector>)
- FourierJFrame - draws axes, vectors, and the traced path (uses DrawingService)
- DrawingService - a class for drawing vectors (calls Drawable::draw); Vector is Drawable
- Vector - a custom class that stores magnitude, phase, frequency and implements "draw" from Drawable
- DrawingContext - converts model space into grid space

Core Concepts:
- Epicycle chain - each vector starts at the tip of the previous (head to tail)
- Animation loop - updates time parameter "t" (time) smoothly

### How to run the visualizer
Run without any program arguments - it will use the heart_64.json file to draw a heart shape
```text
java  -jar ./target/fourier-0.0.1-SNAPSHOT-jar-with-dependencies.jar
```
Run with VM argument -Ddemo=true, but still without arguments; it will create 20 random vectors to draw some unknown shape
```text
java  -Ddemo=true -jar ./target/fourier-0.0.1-SNAPSHOT-jar-with-dependencies.jar
```
Run with an argument - an external json file
```text
java  -jar ./target/fourier-0.0.1-SNAPSHOT-jar-with-dependencies.jar /tmp/clover_3_64.json
```
### Requirements to run the visualizer
OS:
- Linux
- Windows
- MacOS

Java Runtime 17 or above

### 🛠 How to run generate new data (json file)

The Python script used to generate Fourier coefficients lives in:
```text
src/main/resources/generate_fourier_json.py
```
This script converts a shape into a JSON file that the Java visualizer can animate.

#### Step 1 - Define your shape
Inside the Python file, create a function that returns a complex-valued curve:

For example cos(t) + sin(t) 
```python

def my_shape(N=2048):
    t = np.linspace(0, 2*np.pi, N, endpoint=False)
    x = np.cos(t)
    y = np.sin(t)
    return normalize(x + 1j*y)
```
You can use:
- parametric equations
- control points + spline
- any method that produces a closed loop

#### Step 2 - Add a line in the main block
```text
write_json("myshape_128.json", fourier_coeffs(my_shape(), 128))
```
#### Step 3 - Run the python script
```text
python.exe generate_fourier_json.py
```
### Requirements to run the python code to generate
- python 3
- pip
- scipy
- numpy
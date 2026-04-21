import json
import numpy as np
from scipy.interpolate import splprep, splev  # you'll need: pip install scipy

def fourier_coeffs(z, n_terms):
    N = len(z)
    ks = np.arange(N)
    coeffs = []
    # frequencies: 0, 1, -1, 2, -2, ...
    freqs = [0]
    for n in range(1, n_terms // 2 + 1):
        freqs.append(n)
        freqs.append(-n)
    for n in freqs[:n_terms]:
        exp = np.exp(-1j * 2 * np.pi * n * ks / N)
        Cn = (z * exp).sum() / N
        coeffs.append({"n": int(n), "re": float(Cn.real), "im": float(Cn.imag)})
    return coeffs

def normalize(z):
    z = z - z.mean()
    r = np.abs(z).max()
    return z / r

def heart(N=2048):
    t = np.linspace(0, 2*np.pi, N, endpoint=False)
    x = 16*np.sin(t)**3
    y = 13*np.cos(t) - 5*np.cos(2*t) - 2*np.cos(3*t) - np.cos(4*t)
    return normalize(x + 1j*y)

def clover3(N=2048):
    t = np.linspace(0, 2*np.pi, N, endpoint=False)
    r = np.cos(3*t)
    return normalize(r * np.exp(1j*t))

def clover4(N=2048):
    t = np.linspace(0, 2*np.pi, N, endpoint=False)
    r = np.cos(4*t)
    return normalize(r * np.exp(1j*t))

def write_json(name, coeffs):
    with open(name, "w") as f:
        json.dump(coeffs, f, indent=2)

def tux_control_points():
    pts = [
        # Top of head
        (0.00, 1.20),
        (0.12, 1.18),
        (0.22, 1.10),

        # Right cheek
        (0.32, 0.92),
        (0.38, 0.70),
        (0.36, 0.48),

        # Right flipper (outward)
        (0.55, 0.10),
        (0.70, -0.20),
        (0.60, -0.45),

        # Right belly
        (0.40, -0.70),
        (0.25, -0.95),

        # Right foot (flared outward)
        (0.45, -1.15),
        (0.20, -1.25),
        (0.00, -1.28),

        # Left foot
        (-0.20, -1.25),
        (-0.45, -1.15),

        # Left belly
        (-0.25, -0.95),
        (-0.40, -0.70),

        # Left flipper (outward)
        (-0.60, -0.45),
        (-0.70, -0.20),
        (-0.55, 0.10),

        # Left cheek
        (-0.36, 0.48),
        (-0.38, 0.70),
        (-0.32, 0.92),
        (-0.22, 1.10),
        (-0.12, 1.18),

        # Close loop
        (0.00, 1.20),
    ]

    pts = np.array(pts)
    return pts[:,0], pts[:,1]



def tux_outline(N=4096):
    x_ctrl, y_ctrl = tux_control_points()

    dx = np.diff(x_ctrl)
    dy = np.diff(y_ctrl)
    dist = np.hypot(dx, dy)
    s = np.concatenate(([0.0], np.cumsum(dist)))
    s /= s[-1]

    tck, _ = splprep([x_ctrl, y_ctrl], u=s, per=True, s=0.0)

    u_new = np.linspace(0, 1, N, endpoint=False)
    x_new, y_new = splev(u_new, tck)

    z = x_new + 1j*y_new
    return normalize(z)


def batman_control_points():
    pts = [
        # Top center dip
        (0.00, 1.00),
        (0.05, 1.15),
        (0.12, 1.32),

        # Right ear
        (0.18, 1.40),
        (0.26, 1.20),

        # Right head curve
        (0.45, 1.00),
        (0.70, 0.70),

        # Right wing top
        (1.05, 0.30),
        (1.25, 0.00),

        # Right wing scallops
        (1.10, -0.25),
        (0.85, -0.50),
        (0.55, -0.75),
        (0.25, -0.90),

        # Bottom center
        (0.00, -1.00),

        # Left wing scallops
        (-0.25, -0.90),
        (-0.55, -0.75),
        (-0.85, -0.50),
        (-1.10, -0.25),

        # Left wing top
        (-1.25, 0.00),
        (-1.05, 0.30),
        (-0.70, 0.70),
        (-0.45, 1.00),

        # Left ear
        (-0.26, 1.20),
        (-0.18, 1.40),
        (-0.12, 1.32),
        (-0.05, 1.15),

        # Close loop
        (0.00, 1.00),
    ]

    pts = np.array(pts)
    return pts[:,0], pts[:,1]



def batman_outline(N=4096):
    x_ctrl, y_ctrl = batman_control_points()

    dx = np.diff(x_ctrl)
    dy = np.diff(y_ctrl)
    dist = np.hypot(dx, dy)
    s = np.concatenate(([0.0], np.cumsum(dist)))
    s /= s[-1]

    tck, _ = splprep([x_ctrl, y_ctrl], u=s, per=True, s=0.0)

    u_new = np.linspace(0, 1, N, endpoint=False)
    x_new, y_new = splev(u_new, tck)

    z = x_new + 1j*y_new
    return normalize(z)


if __name__ == "__main__":
    #write_json("heart_64.json",   fourier_coeffs(heart(),   64))
    #write_json("clover3_64.json", fourier_coeffs(clover3(), 64))
    #write_json("clover4_64.json", fourier_coeffs(clover4(), 64))
    # For Red Hat–style logo, you’d build z from sampled outline points, then:
    # write_json("redhat_128.json", fourier_coeffs(z_logo, 128))
    write_json("tux_128.json", fourier_coeffs(tux_outline(), 128))
    #write_json("batman_128.json", fourier_coeffs(batman_outline(), 128))
    